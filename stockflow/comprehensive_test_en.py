#!/usr/bin/env python3
"""
StockFlow API Comprehensive Test Script
Test all API endpoints by functional modules
"""

import requests
import json

class StockFlowAPITester:
    def __init__(self, base_url="http://localhost:8080"):
        self.base_url = base_url
        self.token = None
        self.user_id = None
        self.tenant_id = None
        self.member_user_id = None
        
    def log(self, message, level="INFO"):
        """Print log message"""
        print(f"[{level}] {message}")
    
    def make_request(self, method, endpoint, data=None, headers=None):
        """Send HTTP request"""
        url = f"{self.base_url}{endpoint}"
        default_headers = {"Content-Type": "application/json"}
        if self.token:
            default_headers["Authorization"] = f"Bearer {self.token}"
        
        if headers:
            default_headers.update(headers)
        
        try:
            if method.upper() == "GET":
                response = requests.get(url, headers=default_headers)
            elif method.upper() == "POST":
                response = requests.post(url, json=data, headers=default_headers)
            elif method.upper() == "PATCH":
                response = requests.patch(url, json=data, headers=default_headers)
            elif method.upper() == "DELETE":
                response = requests.delete(url, headers=default_headers)
            
            return response
        except requests.exceptions.RequestException as e:
            self.log(f"Request failed: {e}", "ERROR")
            raise

    def test_authentication_module(self):
        """Test authentication module - user registration and login"""
        print("\n" + "="*60)
        print("Authentication Module Test")
        print("="*60)
        
        # 1. Test normal user registration
        print("\n1. Test normal user registration...")
        register_data = {
            "name": "Test User",
            "email": "test@example.com",
            "password": "password123"
        }
        
        try:
            response = self.make_request("POST", "/api/auth/register", register_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                result = response.json()
                self.user_id = result.get("id")
                print(f"   [SUCCESS] Registration successful: {result}")
            elif response.status_code == 409:
                print(f"   [WARNING] Email already exists: {response.text}")
            else:
                print(f"   [FAILED] Registration failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 2. Test user login
        print("\n2. Test user login...")
        login_data = {
            "email": "test@example.com",
            "password": "password123"
        }
        
        try:
            response = self.make_request("POST", "/api/auth/login", login_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 200:
                result = response.json()
                self.token = result.get("token")
                self.user_id = result.get("user", {}).get("id")
                print(f"   [SUCCESS] Login successful: UserID={self.user_id}, Token={self.token[:20]}...")
            else:
                print(f"   [FAILED] Login failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 3. Test invalid email registration
        print("\n3. Test invalid email registration...")
        invalid_register_data = {
            "name": "Invalid User",
            "email": "invalid-email",
            "password": "password123"
        }
        
        try:
            response = self.make_request("POST", "/api/auth/register", invalid_register_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 400:
                print(f"   [SUCCESS] Expected error: Invalid email format")
            else:
                print(f"   [WARNING] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 4. Test short password registration
        print("\n4. Test short password registration...")
        short_password_data = {
            "name": "Short Password User",
            "email": "short@example.com",
            "password": "123"
        }
        
        try:
            response = self.make_request("POST", "/api/auth/register", short_password_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 400:
                print(f"   [SUCCESS] Expected error: Password too short")
            elif response.status_code == 201:
                print(f"   [WARNING] Unexpected pass: {response.json()}")
            else:
                print(f"   [FAILED] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 5. Test wrong password login
        print("\n5. Test wrong password login...")
        wrong_login_data = {
            "email": "test@example.com",
            "password": "wrongpassword"
        }
        
        try:
            response = self.make_request("POST", "/api/auth/login", wrong_login_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 401:
                print(f"   [SUCCESS] Expected error: Wrong password")
            else:
                print(f"   [FAILED] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 6. Test non-existent user login
        print("\n6. Test non-existent user login...")
        nonexistent_login_data = {
            "email": "nonexistent@example.com",
            "password": "password123"
        }
        
        try:
            response = self.make_request("POST", "/api/auth/login", nonexistent_login_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 401:
                print(f"   [SUCCESS] Expected error: User does not exist")
            else:
                print(f"   [FAILED] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 7. Test empty data registration
        print("\n7. Test empty data registration...")
        empty_data = {}
        
        try:
            response = self.make_request("POST", "/api/auth/register", empty_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 400:
                print(f"   [SUCCESS] Expected error: Data validation failed")
            else:
                print(f"   [FAILED] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")

    def test_authorization_module(self):
        """Test authorization module - authentication and permission control"""
        print("\n" + "="*60)
        print("Authorization Module Test")
        print("="*60)
        
        # 1. Test unauthenticated access to protected resources
        print("\n1. Test unauthenticated access to protected resources...")
        try:
            response = requests.get(f"{self.base_url}/api/tenants")
            print(f"   Status Code: {response.status_code}")
            if response.status_code in [401, 403]:
                print(f"   [SUCCESS] Expected error: Authentication required")
            else:
                print(f"   [FAILED] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 2. Test invalid token access
        print("\n2. Test invalid token access...")
        invalid_headers = {"Authorization": "Bearer invalid_token"}
        try:
            response = requests.get(f"{self.base_url}/api/tenants", headers=invalid_headers)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 401:
                print(f"   [SUCCESS] Expected error: Invalid token")
            else:
                print(f"   [FAILED] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 3. Test valid token access
        print("\n3. Test valid token access...")
        if self.token:
            try:
                response = self.make_request("GET", "/api/tenants")
                print(f"   Status Code: {response.status_code}")
                if response.status_code == 200:
                    print(f"   [SUCCESS] Authentication successful: {response.json()}")
                else:
                    print(f"   [FAILED] Authentication failed: {response.text}")
            except Exception as e:
                print(f"   [ERROR] Exception: {e}")
        else:
            print("   [SKIP] Skip test: No valid token")

    def test_tenant_management_module(self):
        """Test tenant management module"""
        print("\n" + "="*60)
        print("Tenant Management Module Test")
        print("="*60)
        
        if not self.token:
            print("   [SKIP] Skip test: Need to login first")
            return
        
        # 1. Test create tenant
        print("\n1. Test create tenant...")
        tenant_data = {
            "name": "My Test Tenant",
            "description": "This is a test tenant"
        }
        
        try:
            response = self.make_request("POST", "/api/tenants", tenant_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                result = response.json()
                self.tenant_id = result.get("id")
                print(f"   [SUCCESS] Create successful: {result}")
            else:
                print(f"   [FAILED] Create failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 2. Test get tenant info
        print("\n2. Test get tenant info...")
        if self.tenant_id:
            try:
                response = self.make_request("GET", f"/api/tenants/{self.tenant_id}")
                print(f"   Status Code: {response.status_code}")
                if response.status_code == 200:
                    print(f"   [SUCCESS] Get successful: {response.json()}")
                else:
                    print(f"   [FAILED] Get failed: {response.text}")
            except Exception as e:
                print(f"   [ERROR] Exception: {e}")
        
        # 3. Test get tenant list
        print("\n3. Test get tenant list...")
        try:
            response = self.make_request("GET", "/api/tenants")
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 200:
                print(f"   [SUCCESS] Get successful: {response.json()}")
            else:
                print(f"   [FAILED] Get failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 4. Test update tenant info
        print("\n4. Test update tenant info...")
        if self.tenant_id:
            update_tenant_data = {
                "name": "Updated Tenant Name",
                "description": "Updated tenant description"
            }
            
            try:
                response = self.make_request("PATCH", f"/api/tenants/{self.tenant_id}", update_tenant_data)
                print(f"   Status Code: {response.status_code}")
                if response.status_code == 200:
                    print(f"   [SUCCESS] Update successful: {response.json()}")
                else:
                    print(f"   [FAILED] Update failed: {response.text}")
            except Exception as e:
                print(f"   [ERROR] Exception: {e}")
        
        # 5. Test get non-existent tenant
        print("\n5. Test get non-existent tenant...")
        try:
            response = self.make_request("GET", "/api/tenants/99999")
            print(f"   Status Code: {response.status_code}")
            if response.status_code in [403, 404]:
                print(f"   [SUCCESS] Expected error: Tenant does not exist or no permission")
            else:
                print(f"   [FAILED] Unexpected result: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 6. Test create duplicate tenant name
        print("\n6. Test create duplicate tenant name...")
        duplicate_tenant_data = {
            "name": "My Test Tenant",  # Duplicate name
            "description": "Duplicate tenant"
        }
        
        try:
            response = self.make_request("POST", "/api/tenants", duplicate_tenant_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                print(f"   [SUCCESS] Create successful: {response.json()}")
            else:
                print(f"   [FAILED] Create failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")

    def test_access_control_module(self):
        """Test access control module"""
        print("\n" + "="*60)
        print("Access Control Module Test")
        print("="*60)
        
        if not self.token or not self.tenant_id:
            print("   [SKIP] Skip test: Need to login and create tenant first")
            return
        
        # 1. Register second user
        print("\n1. Register second user...")
        member_data = {
            "name": "Member User",
            "email": "member@example.com",
            "password": "password123"
        }
        
        try:
            response = self.make_request("POST", "/api/auth/register", member_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                result = response.json()
                self.member_user_id = result.get("id")
                print(f"   [SUCCESS] Registration successful: {result}")
            elif response.status_code == 409:
                print(f"   [WARNING] User already exists: {response.text}")
                self.member_user_id = 2  # Assume existing user ID
            else:
                print(f"   [FAILED] Registration failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 2. Test create access permission
        print("\n2. Test create access permission...")
        access_data = {
            "email": "member@example.com",
            "role": "MEMBER"
        }
        
        try:
            response = self.make_request("POST", f"/api/tenants/{self.tenant_id}/access", access_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 201:
                print(f"   [SUCCESS] Create successful: {response.json()}")
            else:
                print(f"   [FAILED] Create failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 3. Test search access permissions
        print("\n3. Test search access permissions...")
        search_data = {
            "query": "member",
            "page": 0,
            "size": 10
        }
        
        try:
            response = self.make_request("POST", f"/api/tenants/{self.tenant_id}/access/search", search_data)
            print(f"   Status Code: {response.status_code}")
            if response.status_code == 200:
                print(f"   [SUCCESS] Search successful: {response.json()}")
            else:
                print(f"   [FAILED] Search failed: {response.text}")
        except Exception as e:
            print(f"   [ERROR] Exception: {e}")
        
        # 4. Test update access permission
        print("\n4. Test update access permission...")
        if self.member_user_id:
            update_access_data = {
                "role": "ADMIN"
            }
            
            try:
                response = self.make_request("PATCH", f"/api/tenants/{self.tenant_id}/access/{self.member_user_id}", update_access_data)
                print(f"   Status Code: {response.status_code}")
                if response.status_code == 200:
                    print(f"   [SUCCESS] Update successful: {response.json()}")
                else:
                    print(f"   [FAILED] Update failed: {response.text}")
            except Exception as e:
                print(f"   [ERROR] Exception: {e}")
        
        # 5. Test delete access permission
        print("\n5. Test delete access permission...")
        if self.member_user_id:
            try:
                response = self.make_request("DELETE", f"/api/tenants/{self.tenant_id}/access/{self.member_user_id}")
                print(f"   Status Code: {response.status_code}")
                if response.status_code == 204:
                    print(f"   [SUCCESS] Delete successful")
                else:
                    print(f"   [FAILED] Delete failed: {response.text}")
            except Exception as e:
                print(f"   [ERROR] Exception: {e}")

    def run_all_tests(self):
        """Run all test modules"""
        print("StockFlow API Comprehensive Test")
        print("="*60)
        
        # Run tests in module order
        self.test_authentication_module()
        self.test_authorization_module()
        self.test_tenant_management_module()
        self.test_access_control_module()
        
        print("\n" + "="*60)
        print("All Module Tests Completed")
        print("="*60)
        print("Test Coverage:")
        print("  Authentication Module: User registration, login, data validation")
        print("  Authorization Module: Authentication check, permission control")
        print("  Tenant Management: Tenant CRUD operations")
        print("  Access Control: User permission management")

def main():
    """Main function"""
    tester = StockFlowAPITester()
    tester.run_all_tests()

if __name__ == "__main__":
    main()
