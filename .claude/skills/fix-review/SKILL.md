---
name: fix-review
description: PR의 리뷰 코멘트를 읽고 지정한 항목을 수정한다.
argument-hint: "[R1 R3 | all]"
disable-model-invocation: true
allowed-tools: Read Edit Grep Glob Bash(git diff *) Bash(gh pr view *)
---

수정 대상: $ARGUMENTS (비어 있으면 항목을 보여주고 고르게 한다)

1. `gh pr view --json number,comments`로 현재 브랜치의 PR을 조회한다.
2. 항목마다 현재 코드에서 실제 문제인지 먼저 확인한다.
   틀린 지적이면 수정하지 않고 이유를 기록한다.
3. 대상 항목만 최소한으로 수정한다. 관련 없는 리팩터링은 하지 않는다.
4. `./gradlew test`를 실행하고, 실패하면 커밋하지 않고 멈춘다.
5. diff를 보여주고 승인을 받은 뒤 커밋하고 푸시한다.
6. 항목별 결과(수정함 / 수정 안 함과 이유)를 PR 코멘트로 남긴다.
