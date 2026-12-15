# Vocab-Study TDD 需求、接口与测试基线（Red → Green → Refactor）

> **依据文档**：[项目定义文档.md](项目定义文档.md)（已裁剪 US-03 预置词书、US-08 词根词缀、US-09 学习统计，保留 7 条核心用户故事、5 张表、23 个接口）  
> **工程规范**：[工程实践与质量管理.md](工程实践与质量管理.md)  
> **当前阶段**：**TDD Refactor（重构完成）** —— 在全部自动化测试绿灯保护下完成完整前端视图/组件落地、后端编译告警消除与代码结构整理，并通过 Maven 测试、Vitest 单测与 Vite 生产构建验证。

---

## 1. 需求—接口—TDD 用例追踪矩阵（后端）

| 用户故事 | 核心接口 / 组件 | 明确需求与契约规则 | 对应后端测试类 |
| :--- | :--- | :--- | :--- |
| **US-01 账号鉴权** | `POST /api/auth/register`<br>`POST /api/auth/login`<br>`GET /api/auth/me`<br>`JwtService` / `LoginRateLimiter` | 1. 用户名去空格非空，重名返回 `400`；密码 ≥ 6 位且同时含字母与数字，BCrypt 加密存储。<br>2. 登录校验凭证，失败抛 `401` 并累计失败次数；连续 8 次失败触发 `429` 锁定；成功清零计数。<br>3. `JwtService` 生成 HS256 Token 并解析 `userId`，非法/篡改 Token 抛异常。<br>4. 未带有效 Token 访问业务接口返回 `401`。 | `UserServiceTest`<br>`JwtServiceTest`<br>`LoginRateLimiterTest`<br>`ApiContractMockMvcTest` |
| **US-02 单词本** | `GET /api/wordbooks`<br>`POST /api/wordbooks`<br>`PUT /api/wordbooks/{id}`<br>`DELETE /api/wordbooks/{id}` | 1. 列表返回每本词书的 `total` / `due` / `learned` / `mastered` 统计。<br>2. 名称必填（空抛 `400`），默认颜色 `#6d86ff`，`dailyTarget` 裁剪至 `[0, 500]`。<br>3. 修改/删除校验归属权（非本人/不存在抛 `404`），删除时级联删除所属单词。 | `WordbookServiceTest`<br>`ApiContractMockMvcTest` |
| **US-04 单词管理** | `GET/POST /api/words`<br>`GET/PUT/DELETE /api/words/{id}`<br>`POST /api/words/batch`<br>`POST /api/words/backfill-examples`<br>`GET /api/dict/lookup`<br>`GET /api/dict/example` | 1. 新增校验 `term`、`wordbookId` 及词书归属权，初始化 `reps=0, intervalDays=0, ease=2.5, wrong=0, wrongCount=0, mastered=0, dueDate=today`。<br>2. 批量添加跳过空白词条并返回 `{ added }`。<br>3. 例句游标回填按 `afterId` 递增扫描，`limit` 上限 40，返回 `{ filled, scanned, lastId, done }`。<br>4. 查词空白返回 `null`，非空按去空格词条精确查询。 | `WordServiceTest`<br>`DictServiceTest`<br>`ApiContractMockMvcTest` |
| **US-05 间隔重复**<br>**US-06 错题本**<br>**US-07 斩词** | `GET /api/review/due`<br>`GET /api/review/quiz`<br>`POST /api/review/{id}?grade=`<br>`POST/DELETE /api/review/{id}/master` | 1. 艾宾浩斯阶梯 `{1, 2, 4, 7, 15, 30, 60, 120}` 天：<br>   - `again(2)`：重置 `reps=0, intervalDays=0, dueDate=today`，`wrong=1, wrongCount+1`。<br>   - `hard(3)/good(4)`：`reps+1`，查表更新间隔并清除 `wrong=0`。<br>   - `easy(5)`：`reps+2`（跳两级）。<br>   - 答对且 `reps >= 8` 自动毕业 `mastered=1`。<br>   - 非法 `grade` 抛 `400`。<br>2. `setMastered(true)` 置 `mastered=1, wrong=0`；`false` 重置 `reps=0, intervalDays=0, dueDate=today`。<br>3. `quiz`：错题模式无视上限；正常模式优先复习词再补新词并受每日上限约束；`extra=true` 忽略上限；每题生成 ≤ 3 干扰项 + 正确答案，首学词 `fresh=true`。 | `ReviewServiceTest`<br>`ApiContractMockMvcTest` |
| **US-10 每日上限** | `GET /api/settings`<br>`PUT /api/settings`<br>`StatsService`（当日日志记录） | 1. `updateSettings` 将 `dailyNewLimit` 限幅 `[0, 500]`，`dailyReviewLimit` 限幅 `[0, 2000]`。<br>2. 每次复习通过 `review_log` 累加当日 `reviewed` / `correct` / `newCount`，供出题时实时扣减配额。 | `UserServiceTest`<br>`DailyLogServiceTest`<br>`ApiContractMockMvcTest` |

---

## 2. 需求—接口—TDD 用例追踪矩阵（前端 `vocab-vue`）

| 前端模块 | 核心文件 | 明确需求与契约规则 | 对应前端测试文件 |
| :--- | :--- | :--- | :--- |
| **API 客户端与拦截器** | `src/api.js` | 1. 请求自动注入 `Authorization: Bearer <token>`。<br>2. 非 `/auth/` 接口返回 `401` 时触发 `onUnauthorized` 回调；`/auth/login` 返回 `401` 不触发登出。<br>3. 暴露 6 大保留模块 API 方法，参数与 HTTP 路径严格对齐契约。 | `src/__tests__/api.spec.js` |
| **状态管理（Pinia）** | `src/stores/auth.js`<br>`src/stores/wordbooks.js`<br>`src/stores/words.js` | 1. `auth` 登录/注册写入 `localStorage`（`vocab-token` / `vocab-user`），`logout` 清空并重置其他 store。<br>2. `wordbooks` 正确汇总 `totalDue` 及 `byId` 查询，增删改后重载。<br>3. `words` 按 `bookId` 加载、新增、编辑、删除并重载列表。 | `src/__tests__/stores.spec.js` |
| **路由守卫** | `src/router/index.js` | 1. 未登录访问 `/today`、`/study`、`/books`、`/me` 重定向 `/login`。<br>2. 已登录访问 `/login` 重定向 `/today`。<br>3. 未知路径兜底重定向 `/today`。 | `src/__tests__/router.spec.js` |
| **核心交互逻辑与国际化** | `src/i18n.js`<br>`src/views/StudyView.vue` | 1. `localizeServerMessage` 正确本地化服务端认证与限流错误。<br>2. 测验交互（`StudyView`）：`shortMeaning` 截取前两条释义；答对提交 `good`，答错提交 `again` 并将该词追加至队尾重练；拼写模式校验大小写忽略；斩词调用 `api.master`。 | `src/__tests__/study.spec.js` |

---

## 3. 执行与验证命令

```bash
# 后端单元测试与接口契约测试
mvn test

# 前端单元测试（vocab-vue 目录）
npm run test
```
