\set ON_ERROR_STOP on
\getenv bank_password BANK_DB_PASSWORD

CREATE ROLE account_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE account_service OWNER account_service;
REVOKE CONNECT ON DATABASE account_service FROM PUBLIC;

CREATE ROLE api_gateway LOGIN PASSWORD :'bank_password';
CREATE DATABASE api_gateway OWNER api_gateway;
REVOKE CONNECT ON DATABASE api_gateway FROM PUBLIC;

CREATE ROLE authentication_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE authentication_service OWNER authentication_service;
REVOKE CONNECT ON DATABASE authentication_service FROM PUBLIC;

CREATE ROLE beneficiary_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE beneficiary_service OWNER beneficiary_service;
REVOKE CONNECT ON DATABASE beneficiary_service FROM PUBLIC;

CREATE ROLE card_management_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE card_management_service OWNER card_management_service;
REVOKE CONNECT ON DATABASE card_management_service FROM PUBLIC;

CREATE ROLE customer_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE customer_service OWNER customer_service;
REVOKE CONNECT ON DATABASE customer_service FROM PUBLIC;

CREATE ROLE fund_transfer_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE fund_transfer_service OWNER fund_transfer_service;
REVOKE CONNECT ON DATABASE fund_transfer_service FROM PUBLIC;

CREATE ROLE loan_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE loan_service OWNER loan_service;
REVOKE CONNECT ON DATABASE loan_service FROM PUBLIC;

CREATE ROLE notification_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE notification_service OWNER notification_service;
REVOKE CONNECT ON DATABASE notification_service FROM PUBLIC;

CREATE ROLE payment_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE payment_service OWNER payment_service;
REVOKE CONNECT ON DATABASE payment_service FROM PUBLIC;

CREATE ROLE statement_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE statement_service OWNER statement_service;
REVOKE CONNECT ON DATABASE statement_service FROM PUBLIC;

CREATE ROLE transaction_service LOGIN PASSWORD :'bank_password';
CREATE DATABASE transaction_service OWNER transaction_service;
REVOKE CONNECT ON DATABASE transaction_service FROM PUBLIC;
