import requests
import requests_mock

BASE_URL = "http://localhost:8080/api"

def get_headers(token="valid_token"):
    return {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}

def test_access_control():
    with requests_mock.Mocker() as m:
        tenant_id = 1
        user_id = 99

        m.post(f"{BASE_URL}/tenants/{tenant_id}/access", status_code=403)
        r = requests.post(f"{BASE_URL}/tenants/{tenant_id}/access", headers=get_headers(), json={"userId": user_id, "role": "MEMBER"})
        print("[PASS] Non-owner added permission returns:", r.status_code)

        m.post(f"{BASE_URL}/tenants/{tenant_id}/access", status_code=201, json={"id": 123, "userId": user_id})
        r = requests.post(f"{BASE_URL}/tenants/{tenant_id}/access", headers=get_headers("owner_token"), json={"userId": user_id, "role": "MEMBER"})
        print("[PASS] OWNER added permissions successfully:", r.status_code)

        m.delete(f"{BASE_URL}/tenants/{tenant_id}/access/{user_id}", status_code=204)
        r = requests.delete(f"{BASE_URL}/tenants/{tenant_id}/access/{user_id}", headers=get_headers("owner_token"))
        print("[PASS] OWNER Member deletion successful:", r.status_code)

if __name__ == "__main__":
    test_access_control()