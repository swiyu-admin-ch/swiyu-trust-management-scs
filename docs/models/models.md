# swiyu-trust-management-scs - Domain Models

The diagrams are generated from the PlantUML sources next to them: edit the `.puml` and re-run
`generate-svg-from-puml-files.sh`, never the `.svg`.

## Modules

Module dependency diagram illustrating the internal structure and component boundaries of the core business service.

![Modules](module-dependencies.svg)

## Domain Model

![Domain Model](domain-model.svg)

The model shows the persisted state of the service and only statements of Trust Protocol 2 and upward. Trust Protocol 1
support - the identity, issuance and verification trust statements, the VC datastore and the non-compliance list - was
removed in 6.0.0.

Two details the picture cannot show by itself:

- `BusinessPartnerView` is a read model over the `business_partner_view` database view, a full outer join of the local
  `BusinessPartner` projection and the service's own `BusinessPartnerIdentity`. It is never written, and every column
  taken from only one of the two sides is nullable.
- `StatementType` exists twice, once in the management and once in the registry module, with the same values. Each
  module keeps its own copy because a domain does not depend on another module's domain: management uses it for the
  JWT `typ` header when signing, the registry for the persisted statement.
