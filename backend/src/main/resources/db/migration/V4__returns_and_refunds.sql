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
