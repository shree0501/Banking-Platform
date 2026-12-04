-- Stored function: total balance per account type (called from AccountRepository)
CREATE OR REPLACE FUNCTION account_summary()
RETURNS TABLE(acc_type varchar, total_balance numeric, acc_count bigint) AS $$
  SELECT a.account_type::varchar, COALESCE(SUM(a.balance), 0), COUNT(*)
  FROM accounts a GROUP BY a.account_type
$$ LANGUAGE sql;
