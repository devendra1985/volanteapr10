# Volante Engine

A lightweight, template-driven mapping library for bidirectional CJSON ↔ Vendor API transformations.

Declare mappings once in a JSON file. The code generator produces a `@Component` mapper class automatically — no hand-written setter code.

---

## Module Structure

```
volante/
├── volante-engine/          # Framework-agnostic library (JAR)
│   ├── CartridgeMapper      # Generic mapper interface: T map(S source)
│   ├── VolanteMappingService # Entry point: transform(source, mapper)
│   ├── TemplateMapper       # Jackson-based rule engine
│   ├── MappingRule          # One field mapping: source path → target path
│   └── CartridgeMapperCodeGenerator  # Build-time code generator
│
└── volante-dandelion/       # Dandelion vendor integration (Spring Boot)
    ├── src/main/mapping-templates/   # ← JSON templates (source of truth)
    │   ├── DANDELION_CJSON_TO_API.json
    │   └── DANDELION_RESPONSE_TO_CJSON.json
    ├── dto/cjson/            # CjsonPayoutRequest
    ├── dto/dandelion/        # DandelionPayoutRequest, DandelionApiResponse
    └── target/generated-sources/volante/   # ← auto-generated mappers
        └── mapper/
            ├── DandelionCjsonToApiMapper.java     (AUTO-GENERATED)
            └── DandelionResponseToCjsonMapper.java (AUTO-GENERATED)
```

---

## How It Works

### 1. Declare a JSON mapping template

```json
// src/main/mapping-templates/DANDELION_CJSON_TO_API.json
{
  "templateKey"   : "DANDELION_CJSON_TO_API",
  "mapperPackage" : "com.example.volante.dandelion.mapper",
  "sourceClass"   : "com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest",
  "targetClass"   : "com.example.volante.dandelion.dto.dandelion.DandelionPayoutRequest",
  "mappings": [
    { "source": "paymentData.txInf[0].instrId",  "target": "Transaction.OrderNo" },
    { "source": "paymentData.txInf[0].pymtAmt",  "target": "Quotation.PaymentAmount" },
    {
      "source"       : "paymentData.txInf[0].cdtrOrgIdBic",
      "target"       : "Beneficiary.IdentityDocument.BeneIDNo",
      "transform"    : "firstNonBlank",
      "transformArgs": [
        "paymentData.txInf[0].cdtrOrgIdBic",
        "paymentData.txInf[0].cdtrOrgIdLei",
        "paymentData.txInf[0].cdtrOrgIdOthrId"
      ]
    }
  ]
}
```

**Path conventions**
| Side | Convention | Example |
|---|---|---|
| Source (`CjsonPayoutRequest`) | Java field names, dot-separated | `paymentData.txInf[0].instrId` |
| Target (`DandelionPayoutRequest`) | `@JsonProperty` values, dot-separated | `Transaction.OrderNo` |

### 2. Build — generator runs automatically

```
mvn clean package
```

During `generate-sources`, the `exec-maven-plugin` calls `CartridgeMapperCodeGenerator`, which emits:

```java
// target/generated-sources/volante/.../DandelionCjsonToApiMapper.java
// [AUTO-GENERATED] DO NOT EDIT. Source template: DANDELION_CJSON_TO_API.json
@Component
public class DandelionCjsonToApiMapper
        implements CartridgeMapper<CjsonPayoutRequest, DandelionPayoutRequest> {

    @Autowired
    private TemplateMapper templateMapper;

    private static final List<MappingRule> RULES = List.of(
        MappingRule.of("paymentData.txInf[0].instrId", "Transaction.OrderNo"),
        MappingRule.of("paymentData.txInf[0].pymtAmt", "Quotation.PaymentAmount"),
        MappingRule.of("paymentData.txInf[0].cdtrOrgIdBic", "Beneficiary.IdentityDocument.BeneIDNo",
                "firstNonBlank", List.of(...))
    );

    @Override
    public DandelionPayoutRequest map(CjsonPayoutRequest source) {
        return templateMapper.apply(source, DandelionPayoutRequest.class, RULES);
    }
}
```

### 3. Call the library

```java
@RestController
public class DandelionController {

    @Autowired VolanteMappingService volante;
    @Autowired DandelionCjsonToApiMapper cjsonToApiMapper;

    @PostMapping("/cjson-to-api")
    public DandelionPayoutRequest transform(@RequestBody CjsonPayoutRequest cjson) {
        return volante.transform(cjson, cjsonToApiMapper);
    }
}
```

---

## Current Cartridges (volante-dandelion)

| Template file | Template key | Direction | Source | Target |
|---|---|---|---|---|
| `DANDELION_CJSON_TO_API.json` | `DANDELION_CJSON_TO_API` | CJSON → Vendor API | `CjsonPayoutRequest` | `DandelionPayoutRequest` |
| `DANDELION_RESPONSE_TO_CJSON.json` | `DANDELION_RESPONSE_TO_CJSON` | API Response → CJSON | `DandelionApiResponse` | `CjsonPayoutRequest` |

### REST Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/dandelion/cjson-to-api` | Transform CJSON → Dandelion payout request |
| `POST` | `/api/dandelion/response-to-cjson` | Transform Dandelion API response → CJSON |

---

## Adding a New Vendor or API

Follow these 4 steps:

### Step 1 — Add the API DTO

Create the vendor API DTO with `@JsonProperty` annotations matching the exact API JSON keys:

```java
// volante-dandelion/src/main/java/.../dto/newvendor/NewVendorPayoutRequest.java
@Data @JsonIgnoreProperties(ignoreUnknown = true)
public class NewVendorPayoutRequest {
    @JsonProperty("PaymentId")   private String paymentId;
    @JsonProperty("Amount")      private BigDecimal amount;
    @JsonProperty("Currency")    private String currency;
    // ...nested classes with @JsonProperty...
}
```

> **Tip:** If the vendor provides an OpenAPI / Swagger spec, auto-generate this DTO using the `openapi-generator-maven-plugin`.

### Step 2 — Create the JSON mapping template

Create `src/main/mapping-templates/NEWVENDOR_CJSON_TO_API.json`:

```json
{
  "templateKey"   : "NEWVENDOR_CJSON_TO_API",
  "mapperPackage" : "com.example.volante.dandelion.mapper",
  "sourceClass"   : "com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest",
  "targetClass"   : "com.example.volante.dandelion.dto.newvendor.NewVendorPayoutRequest",
  "mappings": [
    { "source": "paymentData.txInf[0].instrId",   "target": "PaymentId" },
    { "source": "paymentData.txInf[0].pymtAmt",   "target": "Amount" },
    { "source": "paymentData.txInf[0].pymtAmtCcy","target": "Currency" }
  ]
}
```

### Step 3 — Build

```bash
mvn clean package
```

The code generator automatically detects the new template and emits `NewvendorCjsonToApiMapper.java`.

### Step 4 — Inject and use

```java
@Autowired NewvendorCjsonToApiMapper newVendorMapper;

DandelionPayoutRequest result = volante.transform(cjson, newVendorMapper);
```

That's it — no hand-written mapper code needed.

---

## Supported Transforms

| Name | Description | Example |
|---|---|---|
| `firstNonBlank` | Returns the first non-blank value from `transformArgs` paths | Pick BIC, then LEI, then OthrId |

To add a new transform, extend `TemplateMapper.resolveValue()` in `volante-engine`.

---

## Running Locally

```bash
# 1. Install the engine library
mvn clean install -pl volante-engine

# 2. Run the Dandelion app (generates mappers automatically)
mvn spring-boot:run -pl volante-dandelion
```

App starts on **http://localhost:8080**.
