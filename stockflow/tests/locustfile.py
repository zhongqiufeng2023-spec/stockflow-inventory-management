import random
import string
from locust import HttpUser, task, between, events


def generate_random_email(prefix: str = "locust") -> str:
	unique_suffix = "".join(random.choices(string.ascii_lowercase + string.digits, k=12))
	return f"{prefix}_{unique_suffix}@test.com"


class StockflowUser(HttpUser):
	wait_time = between(0.3, 1.2)

	login_email: str = "seed_user@test.com"
	login_password: str = "StrongP@ss1"

	def on_start(self) -> None:
		self.login()

	def login(self) -> None:
		with self.client.post(
			"/api/auth/login",
			json={"email": self.login_email, "password": self.login_password},
			catch_response=True,
		) as res:
			if res.status_code != 200 or "Set-Cookie" not in res.headers:
				res.failure(f"login failed: {res.status_code} {res.text}")
			else:
				res.success()

	@task(9)
	def task_login(self) -> None:
		self.login()

	@task(1)
	def task_register(self) -> None:
		email = generate_random_email()
		with self.client.post(
			"/api/auth/register",
			json={"email": email, "password": "StrongP@ss1", "name": "Locust User"},
			catch_response=True,
		) as res:
			if res.status_code not in (200, 201):
				res.failure(f"register failed: {res.status_code} {res.text}")
			else:
				res.success()


@events.quitting.add_listener
def set_exit_code(environment, **kwargs):
	# 简单阈值：失败率 < 0.5%，整体 P95 < 700ms
	stats = environment.stats.total
	fail_rate = stats.fail_ratio if stats.num_requests else 0
	p95 = stats.get_response_time_percentile(0.95)
	if fail_rate > 0.005 or p95 > 700:
		environment.process_exit_code = 1
	else:
		environment.process_exit_code = 0


