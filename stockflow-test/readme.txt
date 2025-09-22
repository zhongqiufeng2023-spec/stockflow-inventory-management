Performance / Load / Stress Testing with ./locustfile.py

Preparation
1. Create a virtual environment and install dependencies.
2. Start the backend and database.
   - Ensure PostgreSQL is running on localhost:5432.
   - Ensure the backend is running at http://localhost:8080.
   - At least one login account must exist:
     Email: seed_user@test.com
     Password: StrongP@ss1
     (If not available, register one manually or import seed data.)

Functional & Security Basic Checks (pytest)
Run:
pytest -q --maxfail=1 --disable-warnings --html=report.html
A test report will be generated at report.html.
(test_auth.py is used for functional and basic security checks.)

Performance Test
Goal: Measure latency and stability under light load.
Run:
locust -f ./locustfile.py --host http://localhost:8080 --users 10 --spawn-rate 5 --run-time 5m --headless

Load Test
Goal: Validate system stability under expected peak load for 5 minutes.
Run:
locust -f ./locustfile.py --host http://localhost:8080 --users 500 --spawn-rate 20 --run-time 5m --headless

Stress Test
Goal: Identify the system’s limits and failure point.

Run:

locust -f ./locustfile.py --host http://localhost:8080 --users 1000 --spawn-rate 100 --run-time 5m --headless

test_auth.py is used for functional and basic security checks, generating report.html.
