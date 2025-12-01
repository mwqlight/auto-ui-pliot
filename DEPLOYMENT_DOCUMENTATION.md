# UI Pilot 部署文档

## 🚀 部署概述

UI Pilot采用前后端分离架构，支持多种部署方式：
- 开发环境：本地开发调试
- 测试环境：Docker容器化部署
- 生产环境：Kubernetes集群部署

## 📋 环境要求

### 开发环境
| 组件 | 版本要求 | 说明 |
|------|----------|------|
| Java | 17+ | Spring Boot 3.0+要求 |
| Node.js | 18+ | Vue 3要求 |
| MySQL | 8.0+ | 数据库 |
| Redis | 6.0+ | 缓存 |
| Maven | 3.6+ | Java构建工具 |
| npm | 8.0+ | Node包管理器 |

### 生产环境
| 组件 | 版本要求 | 说明 |
|------|----------|------|
| Docker | 20.10+ | 容器化部署 |
| Docker Compose | 2.0+ | 容器编排 |
| Kubernetes | 1.24+ | 集群部署 |
| Nginx | 1.20+ | 反向代理 |

## 🔧 本地开发部署

### 1. 环境准备
```bash
# 克隆项目
git clone <repository-url>
cd auto-ui-pliot

# 检查Java版本
java -version

# 检查Node.js版本
node --version

# 检查MySQL和Redis是否启动
mysql -u root -p
redis-cli ping
```

### 2. 后端部署
```bash
# 进入后端目录
cd ui-pilot-backend

# 编译项目
mvn clean compile

# 运行应用
mvn spring-boot:run

# 或者直接运行JAR
mvn clean package
java -jar target/ui-pilot-backend-1.0.0.jar
```

### 3. 前端部署
```bash
# 进入前端目录
cd ui-pilot-frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

### 4. 验证部署
```bash
# 检查后端服务
curl http://localhost:8080/api/v1/health

# 检查前端服务
curl http://localhost:3000

# 检查数据库连接
mysql -u root -p -e "USE ui_pilot; SHOW TABLES;"

# 检查Redis连接
redis-cli ping
```

## 🐳 Docker部署

### 1. Dockerfile配置

#### 后端Dockerfile
```dockerfile
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 复制JAR文件
COPY target/ui-pilot-backend-1.0.0.jar app.jar

# 创建非root用户
RUN addgroup --system spring && adduser --system spring --ingroup spring
USER spring:spring

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

#### 前端Dockerfile
```dockerfile
FROM node:18-alpine as build

# 设置工作目录
WORKDIR /app

# 复制package文件
COPY package*.json ./

# 安装依赖
RUN npm ci --only=production

# 复制源代码
COPY . .

# 构建应用
RUN npm run build

# 生产阶段
FROM nginx:alpine

# 复制构建文件
COPY --from=build /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/nginx.conf

# 暴露端口
EXPOSE 80

# 启动nginx
CMD ["nginx", "-g", "daemon off;"]
```

### 2. Nginx配置
```nginx
server {
    listen 80;
    server_name localhost;
    
    # 前端静态文件
    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }
    
    # API代理
    location /api/ {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

### 3. Docker Compose配置
```yaml
version: '3.8'

services:
  # MySQL数据库
  mysql:
    image: mysql:8.0
    container_name: ui-pilot-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: ui_pilot
      MYSQL_USER: ui_pilot
      MYSQL_PASSWORD: ui_pilot123
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - ui-pilot-network

  # Redis缓存
  redis:
    image: redis:6.2-alpine
    container_name: ui-pilot-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - ui-pilot-network

  # 后端服务
  backend:
    build:
      context: ./ui-pilot-backend
      dockerfile: Dockerfile
    container_name: ui-pilot-backend
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/ui_pilot?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
    networks:
      - ui-pilot-network

  # 前端服务
  frontend:
    build:
      context: ./ui-pilot-frontend
      dockerfile: Dockerfile
    container_name: ui-pilot-frontend
    ports:
      - "80:80"
    depends_on:
      - backend
    networks:
      - ui-pilot-network

volumes:
  mysql_data:
  redis_data:

networks:
  ui-pilot-network:
    driver: bridge
```

### 4. 部署命令
```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f backend
docker-compose logs -f frontend

# 停止服务
docker-compose down
```

## ☸️ Kubernetes部署

### 1. 命名空间配置
```yaml
apiVersion: v1
kind: Namespace
metadata:
  name: ui-pilot
  labels:
    name: ui-pilot
```

### 2. MySQL配置
```yaml
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: mysql
  namespace: ui-pilot
spec:
  serviceName: mysql
  replicas: 1
  selector:
    matchLabels:
      app: mysql
  template:
    metadata:
      labels:
        app: mysql
    spec:
      containers:
      - name: mysql
        image: mysql:8.0
        env:
        - name: MYSQL_ROOT_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: root-password
        - name: MYSQL_DATABASE
          value: "ui_pilot"
        ports:
        - containerPort: 3306
        volumeMounts:
        - name: mysql-persistent-storage
          mountPath: /var/lib/mysql
      volumes:
      - name: mysql-persistent-storage
        persistentVolumeClaim:
          claimName: mysql-pv-claim
---
apiVersion: v1
kind: Service
metadata:
  name: mysql
  namespace: ui-pilot
spec:
  ports:
  - port: 3306
  selector:
    app: mysql
  clusterIP: None
```

### 3. Redis配置
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: redis
  namespace: ui-pilot
spec:
  replicas: 1
  selector:
    matchLabels:
      app: redis
  template:
    metadata:
      labels:
        app: redis
    spec:
      containers:
      - name: redis
        image: redis:6.2-alpine
        ports:
        - containerPort: 6379
---
apiVersion: v1
kind: Service
metadata:
  name: redis
  namespace: ui-pilot
spec:
  ports:
  - port: 6379
  selector:
    app: redis
```

### 4. 后端服务配置
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: backend
  namespace: ui-pilot
spec:
  replicas: 2
  selector:
    matchLabels:
      app: backend
  template:
    metadata:
      labels:
        app: backend
    spec:
      containers:
      - name: backend
        image: ui-pilot-backend:latest
        env:
        - name: SPRING_DATASOURCE_URL
          value: "jdbc:mysql://mysql.ui-pilot.svc.cluster.local:3306/ui_pilot"
        - name: SPRING_REDIS_HOST
          value: "redis"
        ports:
        - containerPort: 8080
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: backend
  namespace: ui-pilot
spec:
  ports:
  - port: 8080
    targetPort: 8080
  selector:
    app: backend
```

### 5. 前端服务配置
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: frontend
  namespace: ui-pilot
spec:
  replicas: 2
  selector:
    matchLabels:
      app: frontend
  template:
    metadata:
      labels:
        app: frontend
    spec:
      containers:
      - name: frontend
        image: ui-pilot-frontend:latest
        ports:
        - containerPort: 80
---
apiVersion: v1
kind: Service
metadata:
  name: frontend
  namespace: ui-pilot
spec:
  type: LoadBalancer
  ports:
  - port: 80
    targetPort: 80
  selector:
    app: frontend
```

### 6. Ingress配置
```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: ui-pilot-ingress
  namespace: ui-pilot
  annotations:
    nginx.ingress.kubernetes.io/rewrite-target: /
spec:
  rules:
  - host: ui-pilot.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: frontend
            port:
              number: 80
      - path: /api
        pathType: Prefix
        backend:
          service:
            name: backend
            port:
              number: 8080
```

### 7. 部署命令
```bash
# 创建命名空间
kubectl apply -f namespace.yaml

# 创建持久化存储
kubectl apply -f persistent-volume.yaml

# 部署数据库
kubectl apply -f mysql.yaml

# 部署Redis
kubectl apply -f redis.yaml

# 部署后端服务
kubectl apply -f backend.yaml

# 部署前端服务
kubectl apply -f frontend.yaml

# 部署Ingress
kubectl apply -f ingress.yaml

# 查看部署状态
kubectl get all -n ui-pilot

# 查看Pod日志
kubectl logs -f deployment/backend -n ui-pilot
```

## 🔒 安全配置

### 1. 环境变量加密
```bash
# 使用Kubernetes Secrets
kubectl create secret generic app-secrets \
  --from-literal=db-password=your-secret-password \
  --from-literal=jwt-secret=your-jwt-secret \
  -n ui-pilot
```

### 2. SSL/TLS配置
```yaml
apiVersion: cert-manager.io/v1
kind: Certificate
metadata:
  name: ui-pilot-tls
  namespace: ui-pilot
spec:
  secretName: ui-pilot-tls-secret
  issuerRef:
    name: letsencrypt-prod
    kind: ClusterIssuer
  commonName: ui-pilot.example.com
  dnsNames:
  - ui-pilot.example.com
```

### 3. 网络安全策略
```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: backend-policy
  namespace: ui-pilot
spec:
  podSelector:
    matchLabels:
      app: backend
  policyTypes:
  - Ingress
  ingress:
  - from:
    - podSelector:
        matchLabels:
          app: frontend
    ports:
    - protocol: TCP
      port: 8080
```

## 📊 监控和日志

### 1. 应用监控配置
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: prometheus-config
  namespace: ui-pilot
data:
  prometheus.yml: |
    global:
      scrape_interval: 15s
    scrape_configs:
    - job_name: 'backend'
      static_configs:
      - targets: ['backend:8080']
    - job_name: 'frontend'
      static_configs:
      - targets: ['frontend:80']
```

### 2. 日志收集配置
```yaml
apiVersion: apps/v1
kind: DaemonSet
metadata:
  name: fluentd
  namespace: ui-pilot
spec:
  selector:
    matchLabels:
      name: fluentd
  template:
    metadata:
      labels:
        name: fluentd
    spec:
      containers:
      - name: fluentd
        image: fluent/fluentd-kubernetes-daemonset:v1.16-debian-elasticsearch8-1
        env:
        - name: FLUENT_ELASTICSEARCH_HOST
          value: "elasticsearch-logging"
        - name: FLUENT_ELASTICSEARCH_PORT
          value: "9200"
```

## 🔄 持续部署

### 1. GitHub Actions配置
```yaml
name: Deploy to Production

on:
  push:
    branches: [ main ]

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3
      
    - name: Set up Docker Buildx
      uses: docker/setup-buildx-action@v2
      
    - name: Build and push backend
      uses: docker/build-push-action@v4
      with:
        context: ./ui-pilot-backend
        push: true
        tags: registry.example.com/ui-pilot/backend:latest
        
    - name: Build and push frontend
      uses: docker/build-push-action@v4
      with:
        context: ./ui-pilot-frontend
        push: true
        tags: registry.example.com/ui-pilot/frontend:latest
        
    - name: Deploy to Kubernetes
      uses: kubectl-action@v1
      with:
        command: apply -f k8s/
        server: ${{ secrets.K8S_SERVER }}
        token: ${{ secrets.K8S_TOKEN }}
```

### 2. 回滚策略
```bash
# 查看部署历史
kubectl rollout history deployment/backend -n ui-pilot

# 回滚到上一个版本
kubectl rollout undo deployment/backend -n ui-pilot

# 回滚到特定版本
kubectl rollout undo deployment/backend --to-revision=2 -n ui-pilot
```

## 🚨 故障排除

### 常见问题

#### 1. 数据库连接失败
```bash
# 检查数据库服务
kubectl get pods -n ui-pilot | grep mysql

# 查看数据库日志
kubectl logs mysql-0 -n ui-pilot

# 检查网络连接
kubectl exec -it backend-pod -n ui-pilot -- nc -zv mysql 3306
```

#### 2. 服务无法访问
```bash
# 检查服务状态
kubectl get services -n ui-pilot

# 检查Ingress配置
kubectl describe ingress ui-pilot-ingress -n ui-pilot

# 检查Pod状态
kubectl get pods -n ui-pilot
```

#### 3. 资源不足
```bash
# 查看资源使用情况
kubectl top pods -n ui-pilot

# 查看节点资源
kubectl top nodes

# 调整资源限制
kubectl edit deployment backend -n ui-pilot
```

### 监控指标
- 应用响应时间：P95 < 300ms
- 错误率：< 1%
- CPU使用率：< 80%
- 内存使用率：< 85%

## 📞 支持信息

### 紧急联系方式
- 技术支持：tech-support@uipilot.com
- 运维团队：ops@uipilot.com
- 值班电话：+86-400-123-4567

### 文档链接
- [API文档](./API_DOCUMENTATION.md)
- [数据库文档](./DATABASE_DOCUMENTATION.md)
- [开发规范](./README.md)

---

**注意**：生产环境部署前请确保完成安全审计和性能测试。