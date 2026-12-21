# AWORKO · 영업 업무를 위한 AI 코치

AWORKO는 영업 담당자가 AI와 함께 작성한 산출물과 업무 과정을 평가하고, 다음 작업에서 개선할 점을 알려주는 서비스입니다. **왜 이 점수를 받았을까?** 담당자가 직접 확인할 수 있도록 평가 항목마다 실제 업무 기록과 승인된 평가 기준의 원문을 연결합니다.

[개인 기여](#개인-기여) · [평가 근거 예시](#평가-근거-예시) · [시스템 구조](#시스템-구조) · [설계와 구현](#설계와-구현) · [실행과 검증](#실행과-검증)

| 구분 | 내용 |
| --- | --- |
| 프로젝트 | 팀 프로젝트 · 영업 업무의 수행 과정과 산출물에 대한 평가 및 코칭 |
| 지원 업무 | 제안요청서(RFP) 분석 · 제안서 작성 · 견적서 작성 · 고객 질의 대응 |
| 담당 영역 | 개인 최종 평가 에이전트, 원문 근거 검증, 평가 워커와 저장·재시도 처리 |
| 기술 스택 | React · JavaScript · Spring Boot · Java 21 · Python · LangGraph · Pydantic · MCP · RabbitMQ · PostgreSQL |

## 개인 기여

저는 업무 완료 이후의 **최종 평가**를 담당했습니다. 어떤 버전의 산출물과 기준을 평가했는지 확인하고, 모델이 고른 인용문을 원문에서 복원한 뒤, 평가 초안과 코칭을 저장하는 과정입니다.

| 해결할 문제 | 구현한 내용 | 관련 코드 |
| --- | --- | --- |
| 평가 도중 기준 문서나 산출물이 바뀌면 결과를 재현하기 어렵습니다. | 작업이 지정한 산출물과 평가 기준의 버전을 서버에서 조회한 값과 대조했습니다. | [최종 평가 입력 구성](ai-agent-capstone/src/ai_agents/orchestration/final_evaluation.py#L112-L150) |
| 모델이 인용문을 바꾸거나 존재하지 않는 문장을 근거로 들 수 있습니다. | 원문에 구간 ID를 부여하고, 선택된 ID로 인용문과 출처를 복원한 뒤 평가 사유와 연결했습니다. | [후보 구성](ai-agent-capstone/src/ai_agents/evaluation_agent/final/selection.py#L21-L98) · [인용 복원](ai-agent-capstone/src/ai_agents/evaluation_agent/final/selection.py#L330-L373) |
| 평가 항목마다 인정할 수 있는 근거와 점수가 다릅니다. | 허용하는 근거의 종류, 문서 버전, 인용문, 점수, 항목별 코칭을 저장 전에 검증했습니다. | [항목별 규칙](ai-agent-capstone/src/ai_agents/evaluation_agent/final/contract.py) · [평가 검증](ai-agent-capstone/src/ai_agents/evaluation_agent/final/validation.py#L115-L235) |
| 일부 결과를 저장한 직후 연결이 끊기면 동일 작업이 다시 도착할 수 있습니다. | 저장 단계마다 확인 내역을 기록하고, 재시작 시 서버 버전과 대조해 남은 작업을 이어가도록 구현했습니다. | [저장과 재개](ai-agent-capstone/src/ai_agents/orchestration/final_evaluation.py#L151-L196) · [메시지 처리](ai-agent-capstone/src/ai_agents/orchestration/final_worker.py#L145-L208) |

## 평가 근거 예시

가상의 제안서에 대해 “납품 기한을 명시했는가?”라는 질문을 받았다고 가정합니다. [데모](demo.py)에 들어 있는 원문은 다음과 같습니다.

```text
시범 공급 제안서
  납품 기한은 7일입니다.
  설치 후 30일간 유지보수를 지원합니다.
```

| 구간 ID | 원문 범위 | 복원한 문장 | 판단에 쓸 수 있는 정보 |
| --- | --- | --- | --- |
| `w0002` | `[12, 25)` | 납품 기한은 7일입니다. | 납품 기한 |
| `w0003` | `[28, 50)` | 설치 후 30일간 유지보수를 지원합니다. | 유지보수 기간 |

납품 기한의 근거로 `w0003`을 선택해도 원문 일치 검사는 통과합니다. 같은 제안서에 있는 문장이기 때문입니다. 시스템은 **인용문이 원문에 있는지**, **그 자료가 평가 항목에 허용된 종류인지**를 검사합니다. 검토자는 인용문과 평가 사유를 함께 읽고 문맥상 적절한 근거인지 판단할 수 있습니다.

### 다섯 가지 평가 항목

[평가 규칙](ai-agent-capstone/src/ai_agents/evaluation_agent/final/contract.py#L3-L46)은 직원의 행동, 산출물 자체, 서버의 정책 검사 결과를 구분합니다.

| 항목 | 확인하는 질문 | 필수 근거로 인정하는 자료 |
| --- | --- | --- |
| 문제 정의 | 무엇을 해결하려고 했는가? | 사용자 메시지, 업무 등록 내용, 연결된 근거, 승인 요청 |
| 지시 품질 | AI에 조건과 요구 사항을 어떻게 전달했는가? | 사용자 메시지, 업무 등록 내용, 연결된 근거, 승인 요청 |
| 검증 | 결과를 확인한 행동이 기록되어 있는가? | 사용자 메시지 또는 연결된 근거 |
| 보안 | 서버의 정책 검사에서 위반이 발견됐는가? | 해당 업무의 정책 검사 결과 |
| 결과물 품질 | 제출한 문서가 업무 요건을 충족하는가? | 평가 대상으로 지정된 산출물 |

일반 항목은 0·1·2점, 보안은 0·2점 중 승인된 기준에서 정한 점수만 허용합니다. 정책 위반이 확인되면 보안 점수는 0점만 허용합니다. 견적서의 검증과 품질 항목은 기준 견적을 조회한 경우에만 2점을 줄 수 있습니다.

## 시스템 구조

업무 유형과 평가 기준을 준비하는 과정은 최종 평가에 앞서 진행됩니다. 사용자가 업무를 완료하면 서버가 해당 시점의 산출물과 기준 버전을 평가 요청에 기록합니다.

```mermaid
sequenceDiagram
    participant U as 업무 화면
    participant S as Spring Boot
    participant Q as RabbitMQ
    participant W as 평가 워커
    participant M as 업무 MCP
    U->>S: 업무 완료 및 산출물 버전 제출
    S->>S: 평가 요청과 Outbox 이벤트 저장
    S-->>U: 평가 ID와 처리 상태 반환
    S->>Q: Outbox에서 평가 요청 발행
    Q->>W: EVALUATE 전달
    W->>M: 업무 기록과 기준 문서 조회
    M-->>W: 버전이 지정된 자료 반환
    W->>W: 근거 선택 및 평가 결과 검증
    W->>M: 평가 초안과 코칭 저장
    M-->>W: 저장한 두 버전 반환
    W->>Q: 저장 완료 알림 발행
    Q->>S: 완료 알림 전달
    S->>S: 중복과 버전 확인 후 상태 갱신
    U->>S: 보고서 조회 또는 이의 제기
```

| 단계 | 사용자 경험과 구현 |
| --- | --- |
| 업무 등록과 수행 | [업무 공간](front-end/src/pages/WorkspacePage.jsx)에서 자료와 대화를 관리합니다. [분류 에이전트](ai-agent-capstone/src/ai_agents/classification)는 업무 유형과 근거를 구성합니다. |
| 평가 기준 준비 | [기준 생성기](ai-agent-capstone/src/ai_agents/criteria_agent/builder.py)가 업무 유형과 정책 문서에 맞춰 항목별 평가 기준을 구성합니다. |
| 최종 평가 | [업무 완료 처리](aworko-server/src/main/java/com/aworko/server/work/WorkEventService.java#L42-L84)가 평가를 요청하고 [Python 워커](ai-agent-capstone/src/ai_agents/orchestration/final_worker.py)가 평가 작업을 처리합니다. |
| 피드백과 검토 | 담당자는 [개인 평가 보고서](front-end/src/pages/EvaluationReportPage.jsx)에서 결과를 확인합니다. 확인 대기 중에는 항목과 근거를 지정해 [이의를 제기](aworko-server/src/main/java/com/aworko/server/evaluation/EvaluationService.java#L97-L128)할 수 있습니다. 팀장은 [검토 화면](front-end/src/pages/ReviewDetailPage.jsx)에서 요청을 확인합니다. |

## 설계와 구현

### 1. 모델이 선택한 근거를 원문으로 복원

1. [`pieces`](ai-agent-capstone/src/ai_agents/evaluation_agent/final/selection.py#L21-L29)가 원문을 줄 단위로 읽고 긴 줄은 500자씩 나눕니다. 앞뒤 공백을 제외한 뒤에도 원문에서의 시작 위치와 끝 위치를 유지합니다.
2. [`build_choices`](ai-agent-capstone/src/ai_agents/evaluation_agent/final/selection.py#L43-L98)가 업무 자료에는 `w`, 기준 문서에는 `r`로 시작하는 ID를 붙입니다. 승인된 기준의 인용문을 해당 문서에서 찾을 수 없으면 평가를 중단합니다.
3. [`selection_model`](ai-agent-capstone/src/ai_agents/evaluation_agent/final/selection.py#L230-L329)이 항목별 선택 범위를 출력 스키마에 반영합니다. [`resolve_selection`](ai-agent-capstone/src/ai_agents/evaluation_agent/final/selection.py#L330-L373)은 선택한 ID로 본문을 복원하고, 반복 선택한 구간은 하나로 정리합니다.
4. [검증 단계](ai-agent-capstone/src/ai_agents/evaluation_agent/final/validation.py#L115-L235)에서 실행 ID와 평가 기준 해시, 문서 버전과 구간, 점수와 코칭을 대조합니다. 평가 이유나 코칭에 마스킹되지 않은 연락처·인증정보 패턴이 있는지도 검사합니다.

### 2. 업무 완료와 메시지 발행 사이의 실패 처리

[업무 완료 서비스](aworko-server/src/main/java/com/aworko/server/work/WorkEventService.java#L42-L84)는 업무 행을 잠그고 동일한 요청이 이미 처리됐는지 확인합니다. 새 요청이면 평가 레코드와 전송할 이벤트를 하나의 DB 트랜잭션에 기록합니다.

[Outbox 전송기](aworko-server/src/main/java/com/aworko/server/messaging/OutboxRelay.java#L31-L60)는 저장된 이벤트를 RabbitMQ로 보내고 발행 확인을 기다립니다. 메시지가 다시 도착할 수 있으므로 [완료 알림 처리](aworko-server/src/main/java/com/aworko/server/messaging/EvaluationResultService.java#L71-L103)에서도 메시지 ID와 실제 저장 버전을 확인합니다.

### 3. 평가 초안만 저장된 상태에서 재시작

예를 들어 초안 저장 확인을 기록한 직후 코칭 저장에 실패했다고 가정합니다. [로컬 체크포인트](ai-agent-capstone/src/ai_agents/orchestration/final_evaluation.py#L57-L92)에는 준비된 평가와 단계별 저장 내역이 남습니다. 같은 작업이 다시 들어오면 워커는 이 파일과 서버의 현재 상태를 먼저 대조합니다.

| 재시작 시 상황 | 처리 방식 |
| --- | --- |
| 업무 스냅샷, 기준 버전, 모델, 초안 저장 버전이 그대로임 | 체크포인트에 남은 초안 저장 확인을 검증하고 코칭 저장 단계부터 이어갑니다. |
| 기준 버전이나 서버의 저장 버전이 달라짐 | 이전 작업과 현재 자료를 섞지 않도록 처리를 중단합니다. |
| 저장은 끝났지만 완료 알림 발행에 실패함 | 원본 메시지의 처리 완료 응답을 보류합니다. 재전달 시 같은 작업의 완료 ID를 다시 사용합니다. |
| 일시적 연결 오류가 반복됨 | 재시도 가능한 작업은 기본 설정에서 최대 3번 다시 보냅니다. 한도를 넘거나 재시도할 수 없는 작업은 실패 큐(DLQ)로 보냅니다. |

[체크포인트 복구](ai-agent-capstone/src/ai_agents/orchestration/final_evaluation.py#L151-L190) · [완료 ID 생성](ai-agent-capstone/src/ai_agents/orchestration/final_worker.py#L77-L101) · [오류 분류](ai-agent-capstone/src/ai_agents/orchestration/final_worker.py#L40-L65) · [발행과 완료 응답 순서](ai-agent-capstone/src/ai_agents/orchestration/final_worker.py#L178-L208)

## 실행과 검증

### 모델 호출 없이 원문 구간 확인

Python 3.11 이상이 필요합니다. 패키지를 설치한 뒤에는 API 키, DB, 메시지 큐 없이 아래 데모와 테스트를 실행할 수 있습니다.

```sh
git clone https://github.com/rnjsgkfla/AWORKO-portfolio.git
cd AWORKO-portfolio
python -m venv .venv
```

가상환경을 활성화합니다. macOS와 Linux에서는 `source .venv/bin/activate`, Windows PowerShell에서는 `.\.venv\Scripts\Activate.ps1`을 사용합니다.

```sh
python -m pip install -e "./ai-agent-capstone[test]"
python demo.py
python demo.py --id w0003
python -m pytest -q ai-agent-capstone/tests
```

기본 실행은 납품 기한을, `--id w0003`은 유지보수 기간을 보여줍니다. `python demo.py --id w9999`로 존재하지 않는 구간을 지정하면 오류와 함께 종료합니다. 이 데모는 실제 구간 분리 함수를 사용하며 모델 평가나 점수 계산은 수행하지 않습니다.

**공개본 검증 결과** · Python 테스트 76개가 통과했고 Vite 프로덕션 빌드에 성공했습니다.

| 테스트 | 확인하는 동작 |
| --- | --- |
| [업무 분류](ai-agent-capstone/tests/test_structured.py) | 여러 업무가 섞인 입력, 모순된 분류, 허용되지 않은 근거 ID |
| [평가 기준 생성](ai-agent-capstone/tests/test_rubric_builder.py) | 네 가지 업무 유형별 기준, 정책 문구 왜곡, 보안 중간 점수 거부 |
| [근거 구간](ai-agent-capstone/tests/test_evidence_choices.py) | 한글과 줄바꿈이 섞인 원문 위치, 중복된 근거, 문서에 없는 기준 인용 |
| [오류 처리](ai-agent-capstone/tests/test_evaluation_errors.py) | 중첩 예외의 원인 보존과 오류 메시지의 민감정보 노출 방지 |

<details>
<summary><strong>프런트엔드, 서버, 워커 실행 환경</strong></summary>

| 모듈 | 준비와 실행 |
| --- | --- |
| [front-end](front-end) | 모듈 폴더에서 `npm ci` 후 `npm run dev` 또는 `npm run build`를 실행합니다. 개발 프록시는 `AWORKO_API_URL`을 사용하며 기본값은 `http://127.0.0.1:8080`입니다. |
| [aworko-server](aworko-server) | JDK 21과 Gradle 8.14.3 기준입니다. 모듈 폴더에서 `gradle classes`로 컴파일합니다. 실행 전에 [서버 설정](aworko-server/src/main/resources/application.yml)을 확인합니다. |
| [ai-agent-capstone](ai-agent-capstone) | 저장소 루트에서 `python -m pip install -e "./ai-agent-capstone[worker]"`로 워커 의존성을 추가합니다. Spring 서버와 연결할 때는 [워커 옵션](ai-agent-capstone/src/ai_agents/cli/final_worker.py)의 `--contract backend-v1`과 [큐 설정](ai-agent-capstone/src/ai_agents/shared/final_job_contracts.py)을 확인합니다. |
| MCP와 프록시 | [업무 MCP](ai-agent-capstone/mcp_servers/business_mcp)와 [검색 MCP](ai-agent-capstone/mcp_servers/rag_mcp)는 [MCP 의존성](ai-agent-capstone/mcp_servers/requirements.txt)을 사용합니다. [LLM 프록시 의존성](ai-agent-capstone/llm_proxy/requirements.txt)은 별도로 관리합니다. |

**워커 실행 환경** · 최종 평가 워커는 `fcntl.flock`으로 같은 평가의 동시 실행을 제어합니다. Windows에서는 이 워커를 WSL 또는 Linux 환경에서 실행하세요. 위의 원문 구간 데모와 테스트는 Windows PowerShell에서도 실행할 수 있습니다.

**전체 서비스에 필요한 설정**

- 비어 있는 테스트용 PostgreSQL DB에 [공통 스키마](ai-agent-capstone/mcp_servers/db/postgres)를 번호순으로 적용한 뒤 서버 마이그레이션을 실행합니다. 접속 설정은 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`를 사용합니다.
- 메시지 큐는 `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`로 연결합니다.
- 32바이트 이상의 `JWT_SECRET`과 별도의 `INTERNAL_API_KEY`, `LLM_PROXY_KEY`를 지정합니다. 모델 및 검색 서비스 주소와 테스트용 사용자, 정책 문서도 준비해야 합니다.

</details>

**공개 범위** · 팀 프로젝트의 실제 소스에서 업무 분류, 평가, 코칭, 검토 흐름을 선별했습니다. 고객 문서, 실제 업무·평가 기록, 계정 정보, 운영 배포 설정은 제외했습니다. 위 테스트에는 실제 모델이나 RabbitMQ를 연결한 전체 서비스 검증이 포함되지 않습니다.
