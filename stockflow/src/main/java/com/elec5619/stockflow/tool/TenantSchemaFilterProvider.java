package com.elec5619.stockflow.tool;

import org.hibernate.tool.schema.spi.SchemaFilter;
import org.hibernate.tool.schema.spi.SchemaFilterProvider;

public final class TenantSchemaFilterProvider implements SchemaFilterProvider {
    private final SchemaFilter filter;
    public TenantSchemaFilterProvider(String schema) { this.filter = new TenantSchemaFilter(schema); }

    @Override public SchemaFilter getCreateFilter()    { return filter; }
    @Override public SchemaFilter getDropFilter()      { return filter; }
    @Override public SchemaFilter getMigrateFilter()   { return filter; }
    @Override public SchemaFilter getValidateFilter()  { return SchemaFilter.ALL; }
    @Override public SchemaFilter getTruncatorFilter() { return filter; }
}
