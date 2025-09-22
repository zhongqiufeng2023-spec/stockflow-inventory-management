import time
import uuid
import requests


BASE = "http://localhost:8080"


def test_register_success():
	email = f"py_{uuid.uuid4().hex[:10]}@test.com"
	r = requests.post(f"{BASE}/api/auth/register", json={
		"email": email,
		"password": "StrongP@ss1",
		"name": "Py User",
	})
	assert r.status_code in (200, 201)


def test_register_duplicate():
	email = f"dup_{uuid.uuid4().hex[:10]}@test.com"
	r1 = requests.post(f"{BASE}/api/auth/register", json={
		"email": email,
		"password": "StrongP@ss1",
		"name": "Dup",
	})
	assert r1.status_code in (200, 201)
	r2 = requests.post(f"{BASE}/api/auth/register", json={
		"email": email,
		"password": "StrongP@ss1",
		"name": "Dup",
	})
	assert r2.status_code in (400, 409)


def test_login_success_and_cookie():
	s = requests.Session()
	r = s.post(f"{BASE}/api/auth/login", json={
		"email": "seed_user@test.com",
		"password": "StrongP@ss1",
	})
	assert r.status_code == 200
	assert any(c.name == "jwt" for c in s.cookies)


def test_protected_requires_auth():
	r = requests.get(f"{BASE}/api/tenants/1")
	assert r.status_code in (401, 403)


def test_jwt_tamper_rejected():
	s = requests.Session()
	s.post(f"{BASE}/api/auth/login", json={
		"email": "seed_user@test.com",
		"password": "StrongP@ss1",
	})
	for c in s.cookies:
		if c.name == "jwt":
			c.value = c.value[::-1]
	r = s.get(f"{BASE}/api/tenants/1")
	assert r.status_code in (401, 403)


def test_bruteforce_like_behavior():
	email = "seed_user@test.com"
	statuses = []
	for _ in range(20):
		r = requests.post(f"{BASE}/api/auth/login", json={
			"email": email,
			"password": "WrongP@ss1",
		})
		statuses.append(r.status_code)
		time.sleep(0.1)
	assert all(s in (401, 429, 423) for s in statuses)


