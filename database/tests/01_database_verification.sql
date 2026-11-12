-- ShopFlow Database Verification

DO $$
DECLARE
    missing_table TEXT;
    required_tables TEXT[] := ARRAY[
        'app_users',
        'categories',
        'customers',
        'products',
        'suppliers',
        'warehouses',
        'inventory_balances',
        'inventory_movements',
        'sales',
        'sale_items',
        'payments',
        'purchases',
        'purchase_items',
        'supplier_payments',
        'audit_logs'
    ];
BEGIN
    FOREACH missing_table IN ARRAY required_tables
    LOOP
        IF to_regclass('public.' || missing_table) IS NULL THEN
            RAISE EXCEPTION 'Missing table: %', missing_table;
        END IF;
    END LOOP;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_proc
        WHERE oid = to_regprocedure(
            'public.apply_inventory_movement()'
        )
    ) THEN
        RAISE EXCEPTION 'Inventory movement function is missing';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_trigger
        WHERE tgname = 'trg_apply_inventory_movement'
          AND NOT tgisinternal
    ) THEN
        RAISE EXCEPTION 'Inventory movement trigger is missing';
    END IF;

    RAISE NOTICE 'ShopFlow database verification passed successfully!';
END $$;