create table route_inventory(
    id varchar(40) primary key, public_path varchar(100) not null, target_service varchar(80) not null
);
insert into route_inventory(id,public_path,target_service) values
    ('customer','/api/customers','customer-service'),
    ('authentication','/api/auth','authentication-service'),
    ('account','/api/accounts','account-service'),
    ('transaction','/api/transactions','transaction-service'),
    ('fund-transfer','/api/transfers','fund-transfer-service'),
    ('payment','/api/payments','payment-service'),
    ('loan','/api/loans','loan-service'),
    ('card-management','/api/cards','card-management-service'),
    ('beneficiary','/api/beneficiaries','beneficiary-service'),
    ('notification','/api/notifications','notification-service'),
    ('statement','/api/statements','statement-service');
