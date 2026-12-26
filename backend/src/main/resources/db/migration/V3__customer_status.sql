ALTER TABLE public.customers
    ADD COLUMN is_active boolean DEFAULT true NOT NULL;
