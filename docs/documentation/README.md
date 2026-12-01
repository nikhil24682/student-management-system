# Current system documentation

This folder describes the implementation that exists in this repository. It is the reference for locating code and understanding the current database, architecture, and request/data flows. Proposed work belongs in [`../planning/`](../planning/).

## Documents

- [Project structure and implementation tracker](./project-structure-tracker.md) — where responsibilities live, current implementation status, and what to update when code changes.
- [Database structure](./database-structure.md) — migration-defined tables, columns, constraints, and relationship diagram.
- [Application architecture and flows](./architecture-and-flows.md) — current component boundaries, browser/API/data-flow diagrams, and request workflows.
- [Database migration and inventory operations](./database-migration-and-inventory.md) — safe migration, inventory, backup, and recovery procedures.

## Source-of-truth and maintenance

- Java entities and repositories describe application mappings and persistence access.
- The versioned Flyway migrations in `src/main/resources/db/migration/` describe the intended SQL schema.
- This documentation does not replace those sources. Update the relevant page in the same change when a material implementation or schema change ships.
- Mermaid diagrams are kept as text so changes can be reviewed with code. GitHub renders Mermaid blocks in Markdown.
- The live database is environment-specific. Confirm its migration history and schema before a deployment or data migration; do not infer production data from these files.

