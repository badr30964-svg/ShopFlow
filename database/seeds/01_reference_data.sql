--
-- PostgreSQL database dump
--

\restrict OLmBAHQJqfvwky0UdPF7EHvo8JHnvIx1CbgYSgR6HuWaYSSAUQzZvkTB8DMnBfl

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Data for Name: categories; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.categories (id, name, description, created_at) OVERRIDING SYSTEM VALUE VALUES (1, 'Electronics', 'electronic device and accessories', '2026-10-21 23:27:56.401648+00');
INSERT INTO public.categories (id, name, description, created_at) OVERRIDING SYSTEM VALUE VALUES (2, 'Food', 'Food and grocery products', '2026-10-21 23:27:56.401648+00');
INSERT INTO public.categories (id, name, description, created_at) OVERRIDING SYSTEM VALUE VALUES (3, 'Clothing', 'Clothes and accessories', '2026-10-21 23:27:56.401648+00');


--
-- Data for Name: warehouses; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.warehouses (id, name, address, is_active, created_at) OVERRIDING SYSTEM VALUE VALUES (1, 'Main warehouse', 'Main Branch', true, '2026-10-21 23:27:56.401648+00');


--
-- Name: categories_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.categories_id_seq', 4, true);


--
-- Name: warehouses_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.warehouses_id_seq', 1, true);


--
-- PostgreSQL database dump complete
--

\unrestrict OLmBAHQJqfvwky0UdPF7EHvo8JHnvIx1CbgYSgR6HuWaYSSAUQzZvkTB8DMnBfl

