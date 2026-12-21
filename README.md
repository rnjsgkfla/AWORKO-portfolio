# AWORKO

**영업 업무의 산출물을 검토하고 개선할 점을 알려주는 AI 코치입니다.** 팀 프로젝트로 개발한 업무 분류, 평가 기준 생성, 근거 검증, 피드백 화면을 담았습니다. 제안요청서 분석, 제안서 작성, 견적서 작성, 고객 질의 대응을 다룹니다.

[업무 분류](ai-agent-capstone/src/ai_agents/classification) · [평가 기준 생성](ai-agent-capstone/src/ai_agents/criteria_agent/builder.py) · [근거 선택](ai-agent-capstone/src/ai_agents/evaluation_agent/final/selection.py) · [검증](ai-agent-capstone/src/ai_agents/evaluation_agent/final/validation.py) · [보고서 화면](front-end/src/pages/EvaluationReportPage.jsx)

## 평가 근거가 실제 문서에 있는지 확인하기

제안서에 납품 조건이 명시됐다는 평가가 나왔다면, 검토자는 해당 문장을 바로 확인할 수 있어야 합니다. AWORKO는 문서를 구간으로 나누고 각 구간에 ID와 원문 위치를 부여합니다. 모델이 근거 ID를 고르면 그 위치에서 인용문을 복원합니다.

[데모](demo.py)는 가상 제안서를 사용합니다. 문서 구간을 나누는 실제 함수를 호출하고 선택한 구간을 출력합니다. Python 3.11 이상 가상환경을 활성화한 뒤 저장소 루트에서 실행하세요. 데모와 아래 테스트는 API 키나 외부 서비스 연결 없이 동작합니다.

```sh
python -m pip install -e "./ai-agent-capstone[test]"
python demo.py
python demo.py --id w0003
python -m pytest -q ai-agent-capstone/tests
```

| 선택한 근거 | 원문 범위 | 복원한 문장 |
| --- | --- | --- |
| `w0002` | `[12, 25)` | 납품 기한은 7일입니다. |
| `w0003` | `[28, 50)` | 설치 후 30일간 유지보수를 지원합니다. |

[근거 선택 테스트](ai-agent-capstone/tests/test_evidence_choices.py)에서는 승인된 근거가 원문에 없는 경우, 동일한 근거가 반복된 경우, 줄바꿈과 긴 한글 문장이 섞인 경우를 다룹니다. 인용문 일치는 평가의 근거를 확인하는 첫 단계입니다. 해당 근거가 점수를 정당화하는지는 별도로 검토해야 합니다.

## 업무에서 보고서까지

```mermaid
flowchart TD
    UI["React · 업무 공간"] --> API["Spring Boot · 업무와 평가 요청"]
    API --> OB["Outbox · 전송 대기 이벤트"]
    OB --> Q["RabbitMQ"]
    Q --> W["Python 워커"]
    W --> G["분류 및 평가 기준 구성"]
    G --> C["기준 승인"]
    C --> E["평가 · 근거 ID 선택"]
    E --> V["원문 및 기준 검증"]
    V --> D["평가 결과 저장"]
    D --> R["개인 및 팀 보고서"]
```

| 관심 지점 | 구현 |
| --- | --- |
| 업무 요청과 평가 처리 분리 | [평가 서비스](aworko-server/src/main/java/com/aworko/server/evaluation/EvaluationService.java)와 [Outbox 전송](aworko-server/src/main/java/com/aworko/server/messaging/OutboxRelay.java)에서 비동기 요청을 추적합니다. |
| 기준 승인과 입력 일치 | [워크플로](ai-agent-capstone/src/ai_agents/evaluation_agent/final/workflow.py)는 실행 ID와 승인된 기준의 해시를 대조합니다. |
| 업무 자료와 검색 연결 | [업무 MCP](ai-agent-capstone/mcp_servers/business_mcp)와 [검색 MCP](ai-agent-capstone/mcp_servers/rag_mcp)가 업무 자료 조회와 문서 검색을 담당합니다. |
| 피드백 전달 | [업무 공간](front-end/src/pages/WorkspacePage.jsx)과 [평가 보고서](front-end/src/pages/EvaluationReportPage.jsx)에서 활동과 평가 결과를 확인합니다. |

## 모듈별 실행 환경

- [front-end](front-end)에서 `npm ci` 후 `npm run dev` 또는 `npm run build`를 실행합니다. `AWORKO_API_URL`을 설정하지 않으면 개발 프록시가 `http://127.0.0.1:8080`으로 연결합니다.
- [aworko-server](aworko-server)는 JDK 21과 Gradle 8.14.3을 사용합니다. 서버 폴더에서 `gradle classes`로 컴파일합니다. [서버 설정](aworko-server/src/main/resources/application.yml)에 필요한 값을 환경변수로 전달합니다.
- [ai-agent-capstone](ai-agent-capstone)은 Python과 LangGraph를 사용합니다. 워커 의존성은 루트에서 `python -m pip install -e "./ai-agent-capstone[worker]"`로 추가합니다. MCP와 프록시의 의존성은 각 모듈의 `requirements.txt`에 있습니다.

### 전체 서비스를 연결할 때

| 구분 | 준비할 항목 |
| --- | --- |
| PostgreSQL | 비어 있는 테스트 DB에 [공통 스키마](ai-agent-capstone/mcp_servers/db/postgres)를 번호 순으로 적용하고 서버 마이그레이션을 실행합니다. `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`를 지정합니다. |
| RabbitMQ | `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD` |
| 인증과 모델 | 32바이트 이상의 `JWT_SECRET`, 별도의 `INTERNAL_API_KEY` 및 `LLM_PROXY_KEY`, 서비스 주소와 모델 설정 |

공개본에는 고객 문서, 실제 업무 기록, 평가 원본, 계정 정보, 팀 배포 설정을 포함하지 않습니다. 전체 흐름을 실행하려면 별도 테스트 조직과 사용자, 가상 문서, 모델 및 검색 서비스가 필요합니다. 로컬 데모는 문서 구간을 찾는 단계까지만 실행합니다.

