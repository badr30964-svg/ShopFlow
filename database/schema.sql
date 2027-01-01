-- ShopFlow database schema
-- Generated from the Flyway migrations in backend/src/main/resources/db/migration.
-- Apply in order to an empty PostgreSQL database.


-- V1__initial_schema.sql
-- ShopFlow initial database schema

CREATE FUNCTION public.apply_inventory_movement() RETURNS trigger
    LANGUAGE plpgsql
    AS $$ declare
	current_qty numeric(12,3);
	new_qty numeric(12,3);
	approver_role varchar(20);
	delta numeric(12,3);

begin

PERFORM 1
from app_users
where id = NEW.user_id and is_active = true;
if not found then RAISE EXCEPTION 'Movement user is missing or inactive';
END IF;

IF NEW.movement_type IS null
or new.movement_type not in ('IN','OUT') THEN
RAISE EXCEPTION 'INVALID INVENTORY MOVE MENT TYPE ';
END IF;

IF NEW.quantity is null or NEW.quantity <= 0 then
raise exception 'MOVEMENT QUANTITY MUST BE GREATER THAN ZERO';
END IF ;


INSERT INTO inventory_balances(
	product_id, warehouse_id, quantity
)
VALUES(
	NEW.product_id, NEW.warehouse_id, 0
)
ON CONFLICT (product_id, warehouse_id) DO NOTHING;

select quantity into current_qty
from inventory_balances
where product_id = NEW.product_id
AND warehouse_id =new.warehouse_id
for update ;

if
 new.movement_type = 'IN' then delta := new.quantity;
else
 delta:= -new.quantity;
 end if ;
 new_qty := current_qty + delta;

 if new_qty < 0 then
  if new.approved_by IS null then
  raise exception 'Insufficient stock: manager approval is required';
  end if ;

 select role into approver_role from app_users
 where id = new.approved_by and is_active = true;

 if not found or approver_role <> 'MANAGER' THEN RAISE EXCEPTION
 'STOCK approval must come from an active manager';
 end if;
end if;

update inventory_balances
set quantity = new_qty,
updated_at = now()
where product_id = new.product_id
and warehouse_id = new.warehouse_id;
return new;
end;
$$;

CREATE TABLE public.app_users (
    id bigint NOT NULL,
    full_name character varying(130) NOT NULL,
    email character varying(255) NOT NULL,
    password_hash text NOT NULL,
    role character varying(20) DEFAULT 'CASHIER'::character varying NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT app_users_role_check CHECK (((role)::text = ANY ((ARRAY['MANAGER'::character varying, 'CASHIER'::character varying])::text[])))
);

ALTER TABLE public.app_users ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.app_users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.audit_logs (
    id bigint NOT NULL,
    user_id bigint,
    action character varying(100) NOT NULL,
    entity_type character varying(80) NOT NULL,
    entity_id bigint,
    details jsonb DEFAULT '{}'::jsonb NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE public.audit_logs ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.audit_logs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.categories (
    id bigint NOT NULL,
    name character varying(100) NOT NULL,
    description text,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE public.categories ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.categories_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.customers (
    id bigint NOT NULL,
    full_name character varying(200) NOT NULL,
    phone character varying(30),
    email character varying(255),
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE public.customers ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.customers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.inventory_balances (
    product_id bigint NOT NULL,
    warehouse_id bigint NOT NULL,
    quantity numeric(12,3) DEFAULT 0 NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);

CREATE TABLE public.inventory_movements (
    id bigint NOT NULL,
    product_id bigint NOT NULL,
    warehouse_id bigint NOT NULL,
    user_id bigint NOT NULL,
    approved_by bigint,
    sale_id bigint,
    purchase_id bigint,
    movement_type character varying(10) NOT NULL,
    quantity numeric(12,3) NOT NULL,
    reason text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT inventory_movements_movement_type_check CHECK (((movement_type)::text = ANY ((ARRAY['IN'::character varying, 'OUT'::character varying])::text[]))),
    CONSTRAINT inventory_movements_quantity_check CHECK ((quantity > (0)::numeric))
);

ALTER TABLE public.inventory_movements ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.inventory_movements_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.payments (
    id bigint NOT NULL,
    sale_id bigint NOT NULL,
    amount numeric(14,2) NOT NULL,
    payment_method character varying(20) NOT NULL,
    status character varying(15) DEFAULT 'COMPLETED'::character varying NOT NULL,
    transaction_reference character varying(150),
    paid_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT payments_amount_check CHECK ((amount > (0)::numeric)),
    CONSTRAINT payments_payment_method_check CHECK (((payment_method)::text = ANY ((ARRAY['CASH'::character varying, 'CARD'::character varying, 'WALLET'::character varying, 'BANK_TRANSFER'::character varying])::text[]))),
    CONSTRAINT payments_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'COMPLETED'::character varying, 'REFUNDED'::character varying])::text[])))
);

ALTER TABLE public.payments ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.payments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.products (
    id bigint NOT NULL,
    category_id bigint,
    sku character varying(50) NOT NULL,
    name character varying(200) NOT NULL,
    description text,
    selling_price numeric(12,2) DEFAULT 0 NOT NULL,
    cost_price numeric(12,2) DEFAULT 0 NOT NULL,
    min_stock_level numeric(12,2) DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT products_cost_price_check CHECK ((cost_price >= (0)::numeric)),
    CONSTRAINT products_min_stock_level_check CHECK ((min_stock_level >= (0)::numeric)),
    CONSTRAINT products_selling_price_check CHECK ((selling_price >= (0)::numeric))
);

ALTER TABLE public.products ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.products_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.purchase_items (
    id bigint NOT NULL,
    purchase_id bigint NOT NULL,
    product_id bigint NOT NULL,
    ordered_quantity numeric(12,3) NOT NULL,
    received_quantity numeric(12,3) DEFAULT 0 NOT NULL,
    unit_cost numeric(12,2) NOT NULL,
    subtotal numeric(14,2) NOT NULL,
    CONSTRAINT purchase_items_check CHECK ((received_quantity <= ordered_quantity)),
    CONSTRAINT purchase_items_check1 CHECK ((subtotal = round((ordered_quantity * unit_cost), 2))),
    CONSTRAINT purchase_items_ordered_quantity_check CHECK ((ordered_quantity > (0)::numeric)),
    CONSTRAINT purchase_items_received_quantity_check CHECK ((received_quantity >= (0)::numeric)),
    CONSTRAINT purchase_items_subtotal_check CHECK ((subtotal >= (0)::numeric)),
    CONSTRAINT purchase_items_unit_cost_check CHECK ((unit_cost >= (0)::numeric))
);

ALTER TABLE public.purchase_items ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.purchase_items_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.purchases (
    id bigint NOT NULL,
    invoice_number character varying(50) NOT NULL,
    supplier_invoice_number character varying(100),
    supplier_id bigint NOT NULL,
    warehouse_id bigint NOT NULL,
    created_by bigint NOT NULL,
    status character varying(20) DEFAULT 'DRAFT'::character varying NOT NULL,
    subtotal numeric(14,2) DEFAULT 0 NOT NULL,
    discount_amount numeric(14,2) DEFAULT 0 NOT NULL,
    total_amount numeric(14,2) DEFAULT 0 NOT NULL,
    notes text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    received_at timestamp with time zone,
    CONSTRAINT purchases_check CHECK ((discount_amount <= subtotal)),
    CONSTRAINT purchases_check1 CHECK ((total_amount = (subtotal - discount_amount))),
    CONSTRAINT purchases_discount_amount_check CHECK ((discount_amount >= (0)::numeric)),
    CONSTRAINT purchases_status_check CHECK (((status)::text = ANY ((ARRAY['DRAFT'::character varying, 'ORDERED'::character varying, 'PARTIALLY_RECEIVED'::character varying, 'RECEIVED'::character varying, 'CANCELLED'::character varying])::text[]))),
    CONSTRAINT purchases_subtotal_check CHECK ((subtotal >= (0)::numeric)),
    CONSTRAINT purchases_total_amount_check CHECK ((total_amount >= (0)::numeric))
);

ALTER TABLE public.purchases ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.purchases_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.sale_items (
    id bigint NOT NULL,
    sale_id bigint NOT NULL,
    product_id bigint NOT NULL,
    quantity numeric(12,3) NOT NULL,
    unit_price numeric(12,2) NOT NULL,
    discount_amount numeric(12,2) DEFAULT 0 NOT NULL,
    subtotal numeric(14,2) NOT NULL,
    unit_cost_at_sale numeric(12,2) DEFAULT 0 NOT NULL,
    CONSTRAINT sale_items_check CHECK ((discount_amount <= (quantity * unit_price))),
    CONSTRAINT sale_items_check1 CHECK ((subtotal = round(((quantity * unit_price) - discount_amount), 2))),
    CONSTRAINT sale_items_discount_amount_check CHECK ((discount_amount >= (0)::numeric)),
    CONSTRAINT sale_items_quantity_check CHECK ((quantity > (0)::numeric)),
    CONSTRAINT sale_items_subtotal_check CHECK ((subtotal >= (0)::numeric)),
    CONSTRAINT sale_items_unit_cost_at_sale_check CHECK ((unit_cost_at_sale >= (0)::numeric)),
    CONSTRAINT sale_items_unit_price_check CHECK ((unit_price >= (0)::numeric))
);

ALTER TABLE public.sale_items ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.sale_items_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.sales (
    id bigint NOT NULL,
    invoice_number character varying(50) NOT NULL,
    user_id bigint NOT NULL,
    warehouse_id bigint NOT NULL,
    customer_id bigint,
    status character varying(20) DEFAULT 'DRAFT'::character varying NOT NULL,
    source character varying(10) DEFAULT 'ONLINE'::character varying NOT NULL,
    client_transaction_id uuid,
    sync_status character varying(15) DEFAULT 'SYNCED'::character varying NOT NULL,
    subtotal numeric(14,2) DEFAULT 0 NOT NULL,
    discount_amount numeric(14,2) DEFAULT 0 NOT NULL,
    total_amount numeric(14,2) DEFAULT 0 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    completed_at timestamp with time zone,
    CONSTRAINT sales_check CHECK ((discount_amount <= subtotal)),
    CONSTRAINT sales_check1 CHECK ((total_amount = (subtotal - discount_amount))),
    CONSTRAINT sales_discount_amount_check CHECK ((discount_amount >= (0)::numeric)),
    CONSTRAINT sales_source_check CHECK (((source)::text = ANY ((ARRAY['ONLINE'::character varying, 'OFFLINE'::character varying])::text[]))),
    CONSTRAINT sales_status_check CHECK (((status)::text = ANY ((ARRAY['DRAFT'::character varying, 'COMPLETED'::character varying, 'CANCELLED'::character varying])::text[]))),
    CONSTRAINT sales_subtotal_check CHECK ((subtotal >= (0)::numeric)),
    CONSTRAINT sales_sync_status_check CHECK (((sync_status)::text = ANY ((ARRAY['SYNCED'::character varying, 'PENDING'::character varying, 'CONFLICT'::character varying])::text[]))),
    CONSTRAINT sales_total_amount_check CHECK ((total_amount >= (0)::numeric))
);

ALTER TABLE public.sales ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.sales_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.supplier_payments (
    id bigint NOT NULL,
    purchase_id bigint NOT NULL,
    amount numeric(14,2) NOT NULL,
    payment_method character varying(20) NOT NULL,
    status character varying(15) DEFAULT 'COMPLETED'::character varying NOT NULL,
    transaction_reference character varying(150),
    paid_by bigint NOT NULL,
    paid_at timestamp with time zone DEFAULT now() NOT NULL,
    notes text,
    CONSTRAINT supplier_payments_amount_check CHECK ((amount > (0)::numeric)),
    CONSTRAINT supplier_payments_payment_method_check CHECK (((payment_method)::text = ANY ((ARRAY['CASH'::character varying, 'CARD'::character varying, 'WALLET'::character varying, 'BANK_TRANSFER'::character varying])::text[]))),
    CONSTRAINT supplier_payments_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'COMPLETED'::character varying, 'REFUNDED'::character varying])::text[])))
);

ALTER TABLE public.supplier_payments ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.supplier_payments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.suppliers (
    id bigint NOT NULL,
    name character varying(200) NOT NULL,
    phone character varying(30),
    email character varying(255),
    address text,
    notes text,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE public.suppliers ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.suppliers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.warehouses (
    id bigint NOT NULL,
    name character varying(200) NOT NULL,
    address text,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE public.warehouses ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.warehouses_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

ALTER TABLE ONLY public.app_users
    ADD CONSTRAINT app_users_email_key UNIQUE (email);

ALTER TABLE ONLY public.app_users
    ADD CONSTRAINT app_users_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT audit_logs_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_name_key UNIQUE (name);

ALTER TABLE ONLY public.categories
    ADD CONSTRAINT categories_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.inventory_balances
    ADD CONSTRAINT inventory_balances_pkey PRIMARY KEY (product_id, warehouse_id);

ALTER TABLE ONLY public.inventory_movements
    ADD CONSTRAINT inventory_movements_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.products
    ADD CONSTRAINT products_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.products
    ADD CONSTRAINT products_sku_key UNIQUE (sku);

ALTER TABLE ONLY public.purchase_items
    ADD CONSTRAINT purchase_items_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.purchases
    ADD CONSTRAINT purchases_invoice_number_key UNIQUE (invoice_number);

ALTER TABLE ONLY public.purchases
    ADD CONSTRAINT purchases_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.sale_items
    ADD CONSTRAINT sale_items_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT sales_client_transaction_id_key UNIQUE (client_transaction_id);

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT sales_invoice_number_key UNIQUE (invoice_number);

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT sales_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.supplier_payments
    ADD CONSTRAINT supplier_payments_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.suppliers
    ADD CONSTRAINT suppliers_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.warehouses
    ADD CONSTRAINT warehouses_name_key UNIQUE (name);

ALTER TABLE ONLY public.warehouses
    ADD CONSTRAINT warehouses_pkey PRIMARY KEY (id);

CREATE INDEX idx_audit_logs_created_at ON public.audit_logs USING btree (created_at);

CREATE INDEX idx_inventory_movements_warehouse_date ON public.inventory_movements USING btree (warehouse_id, created_at);

CREATE INDEX idx_payment_sale ON public.payments USING btree (sale_id);

CREATE INDEX idx_products_category ON public.products USING btree (category_id);

CREATE INDEX idx_sale_items_product ON public.sale_items USING btree (product_id);

CREATE INDEX idx_sales_created_at ON public.sales USING btree (created_at);

CREATE INDEX idx_sales_item_sale ON public.sale_items USING btree (sale_id);

CREATE INDEX idx_sales_status ON public.sales USING btree (status);

CREATE INDEX idx_sales_user ON public.sales USING btree (user_id);

CREATE TRIGGER trg_apply_inventory_movement BEFORE INSERT ON public.inventory_movements FOR EACH ROW EXECUTE FUNCTION public.apply_inventory_movement();

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT audit_logs_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.app_users(id);

ALTER TABLE ONLY public.inventory_balances
    ADD CONSTRAINT inventory_balances_product_id_fkey FOREIGN KEY (product_id) REFERENCES public.products(id);

ALTER TABLE ONLY public.inventory_balances
    ADD CONSTRAINT inventory_balances_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES public.warehouses(id);

ALTER TABLE ONLY public.inventory_movements
    ADD CONSTRAINT inventory_movements_approved_by_fkey FOREIGN KEY (approved_by) REFERENCES public.app_users(id);

ALTER TABLE ONLY public.inventory_movements
    ADD CONSTRAINT inventory_movements_product_id_warehouse_id_fkey FOREIGN KEY (product_id, warehouse_id) REFERENCES public.inventory_balances(product_id, warehouse_id) DEFERRABLE INITIALLY DEFERRED;

ALTER TABLE ONLY public.inventory_movements
    ADD CONSTRAINT inventory_movements_purchase_id_fkey FOREIGN KEY (purchase_id) REFERENCES public.purchases(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.inventory_movements
    ADD CONSTRAINT inventory_movements_sale_id_fkey FOREIGN KEY (sale_id) REFERENCES public.sales(id);

ALTER TABLE ONLY public.inventory_movements
    ADD CONSTRAINT inventory_movements_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.app_users(id);

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_sale_id_fkey FOREIGN KEY (sale_id) REFERENCES public.sales(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.products
    ADD CONSTRAINT products_category_id_fkey FOREIGN KEY (category_id) REFERENCES public.categories(id);

ALTER TABLE ONLY public.purchase_items
    ADD CONSTRAINT purchase_items_product_id_fkey FOREIGN KEY (product_id) REFERENCES public.products(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.purchase_items
    ADD CONSTRAINT purchase_items_purchase_id_fkey FOREIGN KEY (purchase_id) REFERENCES public.purchases(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.purchases
    ADD CONSTRAINT purchases_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.app_users(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.purchases
    ADD CONSTRAINT purchases_supplier_id_fkey FOREIGN KEY (supplier_id) REFERENCES public.suppliers(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.purchases
    ADD CONSTRAINT purchases_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES public.warehouses(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.sale_items
    ADD CONSTRAINT sale_items_product_id_fkey FOREIGN KEY (product_id) REFERENCES public.products(id);

ALTER TABLE ONLY public.sale_items
    ADD CONSTRAINT sale_items_sale_id_fkey FOREIGN KEY (sale_id) REFERENCES public.sales(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT sales_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES public.customers(id);

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT sales_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.app_users(id);

ALTER TABLE ONLY public.sales
    ADD CONSTRAINT sales_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES public.warehouses(id);

ALTER TABLE ONLY public.supplier_payments
    ADD CONSTRAINT supplier_payments_paid_by_fkey FOREIGN KEY (paid_by) REFERENCES public.app_users(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.supplier_payments
    ADD CONSTRAINT supplier_payments_purchase_id_fkey FOREIGN KEY (purchase_id) REFERENCES public.purchases(id) ON DELETE RESTRICT;

-- V2__create_refresh_token.sql
CREATE TABLE refresh_tokens (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL,

    token_hash VARCHAR(64) NOT NULL UNIQUE,

    expires_at TIMESTAMPTZ NOT NULL,

    revoked_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES app_users(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_refresh_tokens_user_id
    ON refresh_tokens(user_id);

CREATE INDEX idx_refresh_tokens_expires_at
    ON refresh_tokens(expires_at);

-- V3__customer_status.sql
ALTER TABLE public.customers
    ADD COLUMN is_active boolean DEFAULT true NOT NULL;


-- V4__returns_and_refunds.sql
CREATE TABLE public.sales_returns (
    id bigint NOT NULL GENERATED ALWAYS AS IDENTITY,
    return_number character varying(50) NOT NULL,
    sale_id bigint NOT NULL,
    requested_by bigint NOT NULL,
    approved_by bigint,
    status character varying(20) DEFAULT 'REQUESTED' NOT NULL,
    reason text,
    notes text,
    inspection_result text,
    restock boolean DEFAULT true NOT NULL,
    refund_amount numeric(14,2) DEFAULT 0 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    completed_at timestamp with time zone,
    CONSTRAINT sales_returns_status_check CHECK (
        status::text = ANY (ARRAY['REQUESTED','APPROVED','REJECTED','COMPLETED']::text[])
    )
);

ALTER TABLE ONLY public.sales_returns
    ADD CONSTRAINT sales_returns_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.sales_returns
    ADD CONSTRAINT sales_returns_return_number_key UNIQUE (return_number);

ALTER TABLE ONLY public.sales_returns
    ADD CONSTRAINT sales_returns_sale_id_fkey FOREIGN KEY (sale_id) REFERENCES public.sales(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.sales_returns
    ADD CONSTRAINT sales_returns_requested_by_fkey FOREIGN KEY (requested_by) REFERENCES public.app_users(id);

ALTER TABLE ONLY public.sales_returns
    ADD CONSTRAINT sales_returns_approved_by_fkey FOREIGN KEY (approved_by) REFERENCES public.app_users(id);

CREATE TABLE public.sales_return_items (
    id bigint NOT NULL GENERATED ALWAYS AS IDENTITY,
    return_id bigint NOT NULL,
    sale_item_id bigint NOT NULL,
    product_id bigint NOT NULL,
    quantity numeric(12,3) NOT NULL,
    unit_price numeric(12,2) NOT NULL,
    subtotal numeric(14,2) NOT NULL,
    CONSTRAINT sales_return_items_quantity_check CHECK (quantity > 0)
);

ALTER TABLE ONLY public.sales_return_items
    ADD CONSTRAINT sales_return_items_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.sales_return_items
    ADD CONSTRAINT sales_return_items_return_id_fkey FOREIGN KEY (return_id) REFERENCES public.sales_returns(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.sales_return_items
    ADD CONSTRAINT sales_return_items_sale_item_id_fkey FOREIGN KEY (sale_item_id) REFERENCES public.sale_items(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.sales_return_items
    ADD CONSTRAINT sales_return_items_product_id_fkey FOREIGN KEY (product_id) REFERENCES public.products(id);

CREATE TABLE public.purchase_returns (
    id bigint NOT NULL GENERATED ALWAYS AS IDENTITY,
    return_number character varying(50) NOT NULL,
    purchase_id bigint NOT NULL,
    supplier_id bigint NOT NULL,
    created_by bigint NOT NULL,
    status character varying(20) DEFAULT 'COMPLETED' NOT NULL,
    reason text,
    total_amount numeric(14,2) DEFAULT 0 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT purchase_returns_status_check CHECK (
        status::text = ANY (ARRAY['REQUESTED','APPROVED','COMPLETED']::text[])
    )
);

ALTER TABLE ONLY public.purchase_returns
    ADD CONSTRAINT purchase_returns_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.purchase_returns
    ADD CONSTRAINT purchase_returns_return_number_key UNIQUE (return_number);

ALTER TABLE ONLY public.purchase_returns
    ADD CONSTRAINT purchase_returns_purchase_id_fkey FOREIGN KEY (purchase_id) REFERENCES public.purchases(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.purchase_returns
    ADD CONSTRAINT purchase_returns_supplier_id_fkey FOREIGN KEY (supplier_id) REFERENCES public.suppliers(id) ON DELETE RESTRICT;

ALTER TABLE ONLY public.purchase_returns
    ADD CONSTRAINT purchase_returns_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.app_users(id);

CREATE TABLE public.purchase_return_items (
    id bigint NOT NULL GENERATED ALWAYS AS IDENTITY,
    return_id bigint NOT NULL,
    product_id bigint NOT NULL,
    quantity numeric(12,3) NOT NULL,
    unit_cost numeric(12,2) NOT NULL,
    subtotal numeric(14,2) NOT NULL,
    CONSTRAINT purchase_return_items_quantity_check CHECK (quantity > 0)
);

ALTER TABLE ONLY public.purchase_return_items
    ADD CONSTRAINT purchase_return_items_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.purchase_return_items
    ADD CONSTRAINT purchase_return_items_return_id_fkey FOREIGN KEY (return_id) REFERENCES public.purchase_returns(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.purchase_return_items
    ADD CONSTRAINT purchase_return_items_product_id_fkey FOREIGN KEY (product_id) REFERENCES public.products(id);

CREATE INDEX idx_sales_returns_sale ON public.sales_returns USING btree (sale_id);

CREATE INDEX idx_sales_returns_status ON public.sales_returns USING btree (status);


-- V5__sale_taxes.sql
ALTER TABLE public.sales
    ADD COLUMN tax_rate numeric(5,2) DEFAULT 0 NOT NULL;

ALTER TABLE public.sales
    ADD COLUMN tax_amount numeric(14,2) DEFAULT 0 NOT NULL;

ALTER TABLE public.sales
    DROP CONSTRAINT sales_check1;

ALTER TABLE public.sales
    ADD CONSTRAINT sales_total_formula_check
    CHECK (total_amount = (subtotal - discount_amount) + tax_amount);

ALTER TABLE public.sales
    ADD CONSTRAINT sales_tax_rate_check CHECK (tax_rate >= 0 AND tax_rate <= 100);

ALTER TABLE public.sales
    ADD CONSTRAINT sales_tax_amount_check CHECK (tax_amount >= 0);


-- V6__settings_and_audit.sql
CREATE TABLE public.app_settings (
    setting_key character varying(100) NOT NULL,
    setting_value character varying(500) NOT NULL,
    description character varying(500),
    updated_by bigint,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.app_settings
    ADD CONSTRAINT app_settings_pkey PRIMARY KEY (setting_key);

ALTER TABLE ONLY public.app_settings
    ADD CONSTRAINT app_settings_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES public.app_users(id);

INSERT INTO public.app_settings (setting_key, setting_value, description) VALUES
    ('store.name', 'ShopFlow', 'Store name printed on receipts'),
    ('tax.default-rate', '0', 'Default tax rate applied to new sales'),
    ('discount.max-percentage', '100', 'Maximum sale discount as a percentage of the subtotal'),
    ('inventory.allow-negative', 'false', 'Whether stock may go below zero without approval');

CREATE INDEX idx_audit_logs_entity ON public.audit_logs USING btree (entity_type, entity_id);

