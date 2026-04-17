# Produces *-exec.jar (see pom classifier) so repackage does not rename the thin jar (fewer Windows locks).
mvn package -DskipTests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -jar target\monitoring-proxy-demo-1.0.0-SNAPSHOT-exec.jar
