# Evals

The MVP evals are lightweight prompt-shape checks. They do not call DeepSeek or
any external provider.

Run:

```bash
python3 run_eval.py
```

The script verifies that fixtures exist and that generated prompt examples keep
the strict replacement-only output contract.
