# EC-I18C — resolved license inventory (2026-12-04 UTC)

Frozen source 6da50066e62f507eae091da897ea153165f269ff. Collector branch qa/ec-i18b-license commit f683e4be5300d19eb587679bcdb62a341991f049, run 47300657363 success. Artifact 15824401887, 44001 bytes, SHA256 d121a3a1116c1580a2a73ddeade1a1e24f00b3b565a4aeda38ad07e35129d895 independently verified, ZIP CRC clean, eight entries. Expires 2026-12-11T08:48:22Z.

Debug 142 coordinates, 103 with resolved artifacts, 137 explicit POM license records, 68 notice occurrences. Release 138 coordinates, 101 with resolved artifacts, 133 explicit POM license records, 66 notice occurrences. All explicit declarations include Apache-2.0; camera-core 1.6.2 additionally declares BSD-3-Clause. Do not treat multiple declarations as an elective license without verifying scope. Three unique notice byte sequences, each independently verified against its content hash, retained in both configurations: two Apache license texts and Jakarta Dependency Injection notice.

Five missing explicit POM declarations in both variants:
- com.google.auto.value:auto-value-annotations:1.6.3 — resolved JAR, no matching top-level notice.
- com.google.guava:failureaccess:1.0.3 — resolved JAR contains META-INF/LICENSE, Apache-2.0.
- com.google.guava:guava:33.7.2-android — resolved JAR contains identical Apache-2.0 license.
- com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava — resolved JAR, no matching top-level notice; verify actual placeholder contents.
- com.google.zxing:core:3.5.4 — resolved JAR, no matching top-level notice.

Missing explicit metadata is not evidence of absent license. Next inspect inherited POM chains, nested AAR JAR notices, CameraX BSD scope and actual packaged artifact reconciliation. No full shipped SBOM or legal clearance. Private durable evidence preservation pending. No application changes; 10159 frozen, physical 0/54, NO-SHIP.

## EC-I18D follow-up

CameraX upstream build metadata attributes additional BSD-3-Clause declaration to included libyuv: https://android.googlesource.com/platform/frameworks/support/+/HEAD/camera/camera-core/build.gradle . Libyuv upstream license https://chromium.googlesource.com/libyuv/libyuv/+/HEAD/LICENSE ; exact bundled revision and notices still need reconciliation. ZXing exact 3.5.4 core license corroborated by https://zxing.github.io/zxing/dependency-management.html ; Auto Value annotations 1.6.3 Apache-2.0 reported by https://mvnrepository.com/artifact/com.google.auto.value/auto-value/1.6.3/dependencies ; ListenableFuture placeholder Apache-2.0 corroborated by https://maven.apache.org/resolver/maven-resolver-impl/dependencies.html and intended empty-artifact behavior by https://central.sonatype.com/artifact/com.google.guava/listenablefuture . These are upstream/published evidence, not effective POM inheritance verification or exact shipped attribution clearance. Expanded collector commit 46d3b8b0d1d0ee5e38e8eb595d4cce2d5a8db462 inspects one level of nested JAR notices, class counts and native library hashes without app build/signing. Results pending inspection. All five absent explicit POM declarations now have corroborating license evidence; no claim of full compliance. 10159 frozen, physical 0/54, NO-SHIP.
