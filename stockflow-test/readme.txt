Performance / Load / Stress Testing with perf/locustfile.py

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
locust -f perf/locustfile.py --host http://localhost:8080 --users 10 --spawn-rate 5 --run-time 5m --headless

Load Test
Goal: Validate system stability under expected peak load for 5 minutes.
Run:
locust -f perf/locustfile.py --host http://localhost:8080 --users 200 --spawn-rate 20 --run-time 5m --headless

Stress Test
Goal: Identify the system’s limits and failure point.
Steps: Gradually increase concurrency until error rate rises significantly or P95 latency exceeds the threshold by 2–3x.

Run sequentially:
locust -f perf/locustfile.py --host http://localhost:8080 --users 200 --spawn-rate 40 --run-time 5m --headless
locust -f perf/locustfile.py --host http://localhost:8080 --users 400 --spawn-rate 80 --run-time 5m --headless
locust -f perf/locustfile.py --host http://localhost:8080 --users 600 --spawn-rate 120 --run-time 5m --headless
