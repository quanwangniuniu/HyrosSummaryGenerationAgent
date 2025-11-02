-- Create Test Organizations
INSERT INTO organization (name, default_industry, staff_size, timezone, retention_days)
VALUES
    ('Test Organization 1', 'Technology', '50-100 employees', 'UTC', 90),
    ('Test Organization 2', 'Finance', '100-500 employees', 'UTC', 90),
    ('Test Organization 3', 'Healthcare', '10-50 employees', 'UTC', 90)
ON CONFLICT DO NOTHING;

-- Create Test Users
-- Password for all test users: TestPassword123!

INSERT INTO app_user (email, password, display_name, role, organization_id, mfa_enabled, timezone)
VALUES
    ('test.user1@example.com', 'TestPassword123!', 'Test User 1', 'ADMIN', (SELECT org_id FROM organization WHERE name = 'Test Organization 1'), false, 'UTC'),
    ('test.user2@example.com', 'TestPassword123!', 'Test User 2', 'USER', (SELECT org_id FROM organization WHERE name = 'Test Organization 1'), false, 'UTC'),
    ('test.user3@example.com', 'TestPassword123!', 'Test User 3', 'ADMIN', (SELECT org_id FROM organization WHERE name = 'Test Organization 2'), false, 'UTC'),
    ('test.user4@example.com', 'TestPassword123!', 'Test User 4', 'USER', (SELECT org_id FROM organization WHERE name = 'Test Organization 2'), false, 'UTC'),
    ('test.user5@example.com', 'TestPassword123!', 'Test User 5', 'ADMIN', (SELECT org_id FROM organization WHERE name = 'Test Organization 3'), false, 'UTC'),
    ('rich.user@example.com', 'TestPassword123!', 'Rich Test User', 'ADMIN', (SELECT org_id FROM organization WHERE name = 'Test Organization 1'), false, 'UTC'),
    ('premium.user@example.com', 'TestPassword123!', 'Premium Test User', 'USER', (SELECT org_id FROM organization WHERE name = 'Test Organization 2'), false, 'UTC')
ON CONFLICT (email) DO NOTHING;

-- Create Token Wallets for Test Users with Large Balances
INSERT INTO token_wallet (user_id, organization_id, balance, updated_at, version)
SELECT
    u.user_id,
    u.organization_id,
    CASE
        WHEN u.email = 'rich.user@example.com' THEN 100000.00
        WHEN u.email = 'premium.user@example.com' THEN 50000.00
        WHEN u.email LIKE 'test.user1%' THEN 10000.00
        WHEN u.email LIKE 'test.user2%' THEN 8000.00
        WHEN u.email LIKE 'test.user3%' THEN 15000.00
        WHEN u.email LIKE 'test.user4%' THEN 12000.00
        WHEN u.email LIKE 'test.user5%' THEN 9000.00
        ELSE 5000.00
    END as balance,
    CURRENT_TIMESTAMP,
    0
FROM app_user u
WHERE u.email IN (
    'test.user1@example.com',
    'test.user2@example.com',
    'test.user3@example.com',
    'test.user4@example.com',
    'test.user5@example.com',
    'rich.user@example.com',
    'premium.user@example.com'
)
ON CONFLICT (user_id, organization_id) DO UPDATE
SET balance = EXCLUDED.balance,
    updated_at = CURRENT_TIMESTAMP;

-- Create Token Transactions (Purchase History) for Test Users
INSERT INTO token_transaction (wallet_id, amount, transaction_type, description, stripe_payment_id, created_at)
SELECT
    tw.wallet_id,
    5000.00,
    'PURCHASE',
    'Initial test token purchase',
    'test_pi_' || tw.wallet_id || '_1',
    CURRENT_TIMESTAMP - INTERVAL '30 days'
FROM token_wallet tw
JOIN app_user u ON tw.user_id = u.user_id
WHERE u.email IN (
    'test.user1@example.com',
    'test.user2@example.com',
    'test.user3@example.com',
    'test.user4@example.com',
    'test.user5@example.com',
    'rich.user@example.com',
    'premium.user@example.com'
);

-- Add additional purchase transactions for rich users
INSERT INTO token_transaction (wallet_id, amount, transaction_type, description, stripe_payment_id, created_at)
SELECT
    tw.wallet_id,
    CASE
        WHEN u.email = 'rich.user@example.com' THEN 25000.00
        WHEN u.email = 'premium.user@example.com' THEN 15000.00
        ELSE 5000.00
    END as amount,
    'PURCHASE',
    'Additional token purchase',
    'test_pi_' || tw.wallet_id || '_2',
    CURRENT_TIMESTAMP - INTERVAL '15 days'
FROM token_wallet tw
JOIN app_user u ON tw.user_id = u.user_id
WHERE u.email IN ('rich.user@example.com', 'premium.user@example.com', 'test.user3@example.com');

-- Add more purchase transactions for the richest user
INSERT INTO token_transaction (wallet_id, amount, transaction_type, description, stripe_payment_id, created_at)
SELECT
    tw.wallet_id,
    70000.00,
    'PURCHASE',
    'Bulk token purchase',
    'test_pi_' || tw.wallet_id || '_3',
    CURRENT_TIMESTAMP - INTERVAL '7 days'
FROM token_wallet tw
JOIN app_user u ON tw.user_id = u.user_id
WHERE u.email = 'rich.user@example.com';

-- Add some usage transactions (negative amounts) to show activity
INSERT INTO token_transaction (wallet_id, amount, transaction_type, description, stripe_payment_id, created_at)
SELECT
    tw.wallet_id,
    -500.00,
    'USAGE',
    'AI Summary Generation',
    NULL,
    CURRENT_TIMESTAMP - INTERVAL '5 days'
FROM token_wallet tw
JOIN app_user u ON tw.user_id = u.user_id
WHERE u.email IN (
    'test.user1@example.com',
    'test.user3@example.com',
    'rich.user@example.com'
);

-- Summary of test accounts created
SELECT
    u.email,
    u.display_name,
    u.role,
    o.name as organization,
    tw.balance as token_balance
FROM app_user u
JOIN organization o ON u.organization_id = o.org_id
LEFT JOIN token_wallet tw ON u.user_id = tw.user_id
WHERE u.email LIKE '%@example.com'
ORDER BY tw.balance DESC NULLS LAST;
