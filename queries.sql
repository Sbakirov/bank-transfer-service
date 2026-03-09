-- Найти ТОП-5 счетов по количеству транзакций за последний месяц
SELECT
    account_number,
    COUNT(*) AS transaction_count
FROM (
         SELECT from_account AS account_number, created_at
         FROM transactions
         WHERE created_at >= NOW() - INTERVAL '1 month'

         UNION ALL

         SELECT to_account AS account_number, created_at
         FROM transactions
         WHERE created_at >= NOW() - INTERVAL '1 month'
     ) AS account_transactions
GROUP BY account_number
ORDER BY transaction_count DESC
LIMIT 5;

-- Посчитать общую сумму переводов за выбранный период
SELECT
    COALESCE(SUM(amount), 0) AS total_transfer_amount
FROM transactions
WHERE transaction_type = 'DEBIT'
  AND status = 'SUCCESS'
  AND created_at BETWEEN :fromDate AND :toDate;

-- Найти счета с отрицательным балансом
SELECT
    id,
    account_number,
    balance,
    active
FROM accounts
WHERE balance < 0;

-- Оптимизировать один из запросов (добавить индекс и объяснить почему)
CREATE INDEX idx_transactions_created_at
    ON transactions (created_at);

-- Этот индекс ускоряет фильтрацию и сортировку по дате операции,
-- что важно для:
-- 1) формирования выписки с фильтром по дате
-- 2) сортировка по дате DESC
-- 3) 5 самых популярных транзакций за последний месяц
-- 4) общей суммы перевода за выбранный период