package com.elec5619.stockflow.tool;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.relational.Namespace;
import org.hibernate.boot.model.relational.Sequence;
import org.hibernate.mapping.Table;
import org.hibernate.tool.schema.spi.SchemaFilter;

import java.util.Locale;
import java.util.Objects;

public final class TenantSchemaFilter implements SchemaFilter {
    private final String target;

    public TenantSchemaFilter(String schema) {
        this.target = normalize(schema);
    }

    private static String normalize(String s) {
        if (s == null) return null;
        String noQuotes = s.replace("\"", "");
        return noQuotes.toLowerCase(Locale.ROOT);
    }

    private boolean sameSchema(Identifier id) {
        String actual = (id == null ? null : id.getText());
        return Objects.equals(target, normalize(actual));
    }

    @Override
    public boolean includeNamespace(Namespace ns) {
        Identifier schemaId = ns.getName().getSchema();
        return (schemaId == null) || sameSchema(schemaId);
    }

    @Override
    public boolean includeTable(Table table) {
        Identifier schemaId = table.getQualifiedTableName().getSchemaName();
        return (schemaId == null) || sameSchema(schemaId);
    }

    @Override
    public boolean includeSequence(Sequence sequence) {
        Identifier schemaId = sequence.getName().getSchemaName();
        return (schemaId == null) || sameSchema(schemaId);
    }
}


