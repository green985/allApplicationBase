# Deployment Rules

## Local Deployment

- After implementing and verifying a code change affecting the KMP web application, deploy the
  updated application to the local preview automatically, without waiting for a separate request.
- Use the project's configured local deployment action. If unavailable, build the web application
  with `./gradlew :kmpFeatures:wasmJsBrowserDistribution --no-daemon` and serve the generated
  distribution through the local preview server.
- Verify that the updated local application is accessible. Include its working URL in the final
  response.
- If local deployment fails, report the actual blocker; do not claim success.
- Never deploy to production, push, or merge into `main` without an explicit request.
