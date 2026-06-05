--
-- PostgreSQL database dump
--

\restrict lWzaUXLyQjOAEFRWbe2F7zV4TR9eMgmq91pBI9qDAbGKkeh0QqMn0HDxPDROTVI

-- Dumped from database version 18.0
-- Dumped by pg_dump version 18.0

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
-- Data for Name: customers; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.customers VALUES (1, 'Kigali, Gasabo', 'jean@example.com', 'Jean Uwimana', '1199880012345678', '+250788123456', 'ACTIVE');
INSERT INTO public.customers VALUES (2, 'Kigali, Gasabo', 'jean2@example.com', 'Jean Uwimana', '1188880012345698', '+250788123456', 'ACTIVE');


--
-- Data for Name: meters; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.meters VALUES (1, '2024-01-15', 'WTR-001-2025', 'WATER', 'ACTIVE', 1);
INSERT INTO public.meters VALUES (2, '2024-01-15', 'WTR-006-2025', 'WATER', 'ACTIVE', 2);


--
-- Data for Name: meter_readings; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.meter_readings VALUES (1, 5, 2025, 50.00, 150.00, 100.00, '2025-05-15', 1);
INSERT INTO public.meter_readings VALUES (2, 6, 2025, 50.00, 150.00, 100.00, '2025-06-05', 1);


--
-- Data for Name: tariffs; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.tariffs VALUES (1, '2025-01-01', 2000.00, 'WATER', 5.00, 500.00, 'FLAT', 18.00, 1);
INSERT INTO public.tariffs VALUES (2, '2025-01-01', 1500.00, 'ELECTRICITY', 5.00, 120.00, 'FLAT', 18.00, 1);


--
-- Data for Name: bills; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.bills VALUES (1, 31860.00, 'BILL-2025-05-WTR-001-2025-CD43B241', 5, 2025, 25000.00, 2000.00, 0.00, 0.00, 'PAID', 4860.00, 31860.00, 1, 1, 1, 1);
INSERT INTO public.bills VALUES (2, 31860.00, 'BILL-2025-06-WTR-001-2025-C9957DFD', 6, 2025, 25000.00, 2000.00, 0.00, 0.00, 'PAID', 4860.00, 31860.00, 1, 1, 2, 1);


--
-- Data for Name: notifications; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.notifications VALUES (1, '2026-06-05 09:53:51.725088', 'Dear Jean Uwimana, Your 5/2025 utility bill of 31860.00 FRW has been successfully processed.', 1, 1);
INSERT INTO public.notifications VALUES (2, '2026-06-05 09:53:57.456402', 'Dear Jean Uwimana, Your 5/2025 utility bill of 31860.00 FRW has been successfully processed.', 1, 1);
INSERT INTO public.notifications VALUES (3, '2026-06-05 10:14:31.813222', 'Dear Jean Uwimana, Your 6/2025 utility bill of 31860.00 FRW has been successfully processed.', 2, 1);
INSERT INTO public.notifications VALUES (4, '2026-06-05 10:19:01.443985', 'Dear Jean Uwimana, Your 6/2025 utility bill of 31860.00 FRW has been successfully processed.', 2, 1);


--
-- Data for Name: payments; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.payments VALUES (1, 31860.00, '2026-06-05 09:53:57.457757', 'MOBILE_MONEY', 1);
INSERT INTO public.payments VALUES (2, 31860.00, '2026-06-05 08:17:31.53', 'MOBILE_MONEY', 2);


--
-- Data for Name: tariff_tiers; Type: TABLE DATA; Schema: public; Owner: postgres
--



--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

INSERT INTO public.users VALUES (1, 'admin@wasac.rw', 'System Administrator', '$2a$10$hVi4ZI/9cO.3rQ1w393ZSuuvIGd7qvPO7GbHUewvXLXfxx0uuT4r.', '+250788000000', 'ROLE_ADMIN', 'ACTIVE', NULL);
INSERT INTO public.users VALUES (2, 'operator@wasac.rw', 'Marie Operator', '$2a$10$CK6qhOQrsE4mkRBy2BlqQ.4BEFOFEj5JOQWvrLLqy0a/WLY4pnuIO', '+250788111222', 'ROLE_OPERATOR', 'ACTIVE', NULL);
INSERT INTO public.users VALUES (3, 'nyirabisabo@wasac.rw', 'Nyirabisabo Edvine', '$2a$10$5pBdW87iBL6PeHpj3zUM4uqWLs/I1gmu/WvovEAlbIF3KQTMHS0ky', '0788919115', 'ROLE_OPERATOR', 'ACTIVE', NULL);


--
-- Name: bills_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.bills_id_seq', 2, true);


--
-- Name: customers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.customers_id_seq', 2, true);


--
-- Name: meter_readings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.meter_readings_id_seq', 2, true);


--
-- Name: meters_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.meters_id_seq', 2, true);


--
-- Name: notifications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.notifications_id_seq', 4, true);


--
-- Name: payments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.payments_id_seq', 2, true);


--
-- Name: tariff_tiers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.tariff_tiers_id_seq', 1, false);


--
-- Name: tariffs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.tariffs_id_seq', 2, true);


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 3, true);


--
-- PostgreSQL database dump complete
--

\unrestrict lWzaUXLyQjOAEFRWbe2F7zV4TR9eMgmq91pBI9qDAbGKkeh0QqMn0HDxPDROTVI

