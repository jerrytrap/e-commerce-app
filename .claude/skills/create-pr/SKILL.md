---
name: create-pr
description: 변경분을 리뷰한 뒤 PR을 생성한다.
argument-hint: "[base-branch]"
disable-model-invocation: true
allowed-tools: Read Grep Bash(git status *) Bash(git diff *) Bash(git log *)
---

기준 브랜치는 "$ARGUMENTS"다. 비어 있으면 main을 쓴다.

1. 현재 브랜치가 기준 브랜치이거나 커밋되지 않은 변경이 있으면 멈춘다.
2. `./gradlew test`를 실행한다. 실패하면 멈추고 원인을 알린다. 
3. 푸시하고 `gh pr create`로 PR을 만든다.
4. 만들어진 PR 번호를 넘겨 start-code-review 스킬을 실행한다.
5. 리뷰 결과를 그 PR에 `gh pr comment`로 남긴다. 항목마다 R1, R2처럼 번호를 붙인다.
6. 리뷰 요약을 알려주고 끝낸다. 코드는 수정하지 않는다.
