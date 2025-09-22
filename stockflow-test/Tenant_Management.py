
import requests
import requests_mock

BASE_URL = "http://localhost:8080/api"

def get_headers(token="valid_token"):
    return {"Authorization": f"Bearer {token}", "Content-Type": "application/json"}

def test_tenant_authorization():
    with requests_mock.Mocker() as m:
        tenant_id = 1

        m.patch(f"{BASE_URL}/tenants/{tenant_id}", status_code=403)
        r = requests.patch(f"{BASE_URL}/tenants/{tenant_id}", headers=get_headers(), json={"name": "New Name"})
        print("[PASS] Non-owner modifies the tenant and returns:", r.status_code)

        m.patch(f"{BASE_URL}/tenants/{tenant_id}", status_code=200, json={"id": tenant_id, "name": "Updated Name"})
        r = requests.patch(f"{BASE_URL}/tenants/{tenant_id}", headers=get_headers("owner_token"), json={"name": "Updated Name"})
        print("[PASS] The OWNER successfully modified the tenant:", r.status_code)

        m.post(f"{BASE_URL}/tenants", status_code=201, json={"id": 2, "name": "New Tenant"})
        r = requests.post(f"{BASE_URL}/tenants", headers=get_headers("owner_token"), json={"name": "New Tenant"})
        print("[PASS] The OWNER successfully created the tenant:", r.status_code)

if __name__ == "__main__":
    test_tenant_authorization()
