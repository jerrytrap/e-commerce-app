---
name: create-pr
description: 변경분을 리뷰한 뒤 PR을 생성한다.
argument-hint: "[합쳐질 브랜치, 예: develop]"
disable-model-invocation: true
allowed-tools: Read Grep Bash(git status *) Bash(git diff *) Bash(git log *)
---

합쳐질 브랜치는 "$ARGUMENTS"다. 비어 있으면 저장소의 기본 브랜치를 쓴다.

1. 현재 브랜치가 합쳐질 브랜치이거나 커밋되지 않은 변경이 있으면 멈춘다.
2. `./gradlew test`를 실행한다. 실패하면 멈추고 원인을 알린다.
3. 푸시하고 `gh pr create --base <합쳐질 브랜치>`로 PR을 만든다.
   - 제목과 본문은 CLAUDE.md의 규칙을 따른다.
   - 이미 열린 PR이 있으면 새로 만들지 않고 그 PR을 쓴다.
4. PR 번호를 넘겨 /code-review:code-review --comment 스킬을 실행한다.
   PR 코멘트 등록은 그 스킬이 처리하므로 여기서 따로 남기지 않는다.
5. PR 링크와 리뷰 요약을 알려주고 끝낸다. 코드는 수정하지 않는다.
