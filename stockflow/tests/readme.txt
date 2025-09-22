perf/locustfile.py 做性能/负载/压力

测试准备
1) 创建虚拟环境并安装依赖
2) 启动后端与数据库
确保 PostgreSQL 在 localhost:5432 可用，后端在 http://localhost:8080
至少存在一个可登录账号：seed_user@test.com / StrongP@ss1（如无，请先手动注册一个或导入种子数据）

功能与安全基础检查（pytest）
运行：
pytest -q --maxfail=1 --disable-warnings --html=report.html
报告会生成在 report.html。

性能测试（Performance）
目标：轻载下测延迟与稳定性
运行：
locust -f perf\locustfile.py --host http://localhost:8080 --users 10 --spawn-rate 5 --run-time 5m --headless

负载测试（Load）
目标：预期峰值下稳定运行 5 分钟
locust -f perf\locustfile.py --host http://localhost:8080 --users 200 --spawn-rate 20 --run-time 5m --headless

压力测试（Stress）
目标：找到系统极限与失效点
步骤：分阶段提高并发，直到错误率明显升高或 P95>阈值 2–3 倍
locust -f perf\locustfile.py --host http://localhost:8080 --users 200 --spawn-rate 40 --run-time 5m --headless
locust -f perf\locustfile.py --host http://localhost:8080 --users 400 --spawn-rate 80 --run-time 5m --headless
locust -f perf\locustfile.py --host http://localhost:8080 --users 600 --spawn-rate 120 --run-time 5m --headless

稳定性 / 耐久性测试（Soak）
Locust Web UI

test_auth.py 用于功能与基础安全检查 生成report.html