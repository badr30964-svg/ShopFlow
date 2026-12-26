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
