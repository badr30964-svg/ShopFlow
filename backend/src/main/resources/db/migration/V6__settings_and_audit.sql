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
