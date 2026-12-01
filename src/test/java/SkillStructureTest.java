import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Checks the skill directory against the Agent Skills specification and for broken links between its files.
 */
class SkillStructureTest {
  static final Path SKILL = Path.of("plugin/skills/jeaf-modeling-skill");

  static String frontMatterValue( String pFrontMatter, String pKey ) {
    Matcher lMatcher = Pattern.compile("(?m)^" + pKey + ":\\s*(.*)$").matcher(pFrontMatter);
    return lMatcher.find() ? lMatcher.group(1).trim() : null;
  }

  @Test
  void frontMatterFollowsTheSpecification( ) throws IOException {
    String lSkill = Files.readString(SKILL.resolve("SKILL.md"), StandardCharsets.UTF_8);
    assertTrue(lSkill.startsWith("---\n"), "SKILL.md must start with YAML front matter");
    String lFrontMatter = lSkill.substring(4, lSkill.indexOf("\n---", 4));
    String lName = frontMatterValue(lFrontMatter, "name");
    assertEquals(SKILL.getFileName().toString(), lName, "name must match the directory");
    assertTrue(lName.matches("[a-z0-9]+(-[a-z0-9]+)*") && lName.length() <= 64, "invalid name " + lName);
    String lDescription = frontMatterValue(lFrontMatter, "description");
    assertTrue(lDescription != null && !lDescription.isEmpty() && lDescription.length() <= 1024,
        "description must have 1 to 1024 characters");
    String lCompatibility = frontMatterValue(lFrontMatter, "compatibility");
    assertTrue(lCompatibility == null || lCompatibility.length() <= 500, "compatibility has more than 500 characters");
    assertTrue(lSkill.split("\n").length < 500, "SKILL.md should have less than 500 lines");
  }

  @Test
  void generatedReferencesExist( ) {
    for (String lFile : List.of("jmm/index.md", "jmm/RESTOperation.md", "checks.md", "versions.md", "uml-magicdraw.md", "jma-usage.md",
        "jma/modeling-assistant.md", "guidelines/common-modeling-guidelines.md")) {
      assertTrue(Files.exists(SKILL.resolve("references").resolve(lFile)), "missing reference file " + lFile);
    }
  }

  @Test
  void relativeLinksResolve( ) throws IOException {
    Pattern lLink = Pattern.compile("\\]\\(([^)\\s]+)\\)");
    List<String> lBroken = new ArrayList<>();
    try (Stream<Path> lFiles = Files.walk(SKILL)) {
      for (Path lFile : lFiles.filter(p -> p.toString().endsWith(".md")).toList()) {
        Matcher lMatcher = lLink.matcher(Files.readString(lFile, StandardCharsets.UTF_8));
        while (lMatcher.find()) {
          String lTarget = lMatcher.group(1);
          if (lTarget.matches("^[a-zA-Z][a-zA-Z0-9+.-]*:.*") || lTarget.startsWith("#")) {
            continue;
          }
          Path lResolved = lFile.getParent().resolve(lTarget.replaceAll("#.*$", "")).normalize();
          if (!Files.exists(lResolved)) {
            lBroken.add(lFile + " -> " + lTarget);
          }
        }
      }
    }
    assertTrue(lBroken.isEmpty(), "broken links:\n" + String.join("\n", lBroken));
  }

  @Test
  void excludedContentIsNotPartOfTheSkill( ) throws IOException {
    for (String lStereotype : GenerateReferences.EXCLUDED_STEREOTYPES) {
      assertTrue(Files.notExists(SKILL.resolve("references/jmm/" + lStereotype + ".md")), "page of «" + lStereotype + "»");
    }
    Pattern lExcluded = Pattern.compile("«(" + String.join("|", GenerateReferences.EXCLUDED_STEREOTYPES) + ")»");
    List<String> lFound = new ArrayList<>();
    try (Stream<Path> lFiles = Files.walk(SKILL)) {
      for (Path lFile : lFiles.filter(p -> p.toString().endsWith(".md")).toList()) {
        String lContent = Files.readString(lFile, StandardCharsets.UTF_8);
        Matcher lMatcher = lExcluded.matcher(lContent);
        while (lMatcher.find()) {
          lFound.add(lFile + ": " + lMatcher.group());
        }
        if (lFile.startsWith(SKILL.resolve("references/jmm")) && lContent.matches("(?s).*`(severity|errorCode)`.*")) {
          lFound.add(lFile + ": severity / errorCode");
        }
      }
    }
    assertTrue(lFound.isEmpty(), "excluded content found:\n" + String.join("\n", lFound));
    for (String lCheck : GenerateReferences.EXCLUDED_CHECKS) {
      assertTrue(!Files.readString(SKILL.resolve("references/checks.md")).contains("## " + lCheck + " "), "check " + lCheck);
    }
  }

  @Test
  void nonMandatoryChecksShowTheirExclusion( ) throws IOException {
    String lChecks = Files.readString(SKILL.resolve("references/checks.md"), StandardCharsets.UTF_8);
    assertTrue(lChecks.contains("<excludedChecks>9202;9211</excludedChecks>"), "exclusion snippet");
    String lCheck9202 = lChecks.substring(lChecks.indexOf("## 9202 "), lChecks.indexOf("## 9203 "));
    assertTrue(lCheck9202.contains("`<excludedChecks>9202</excludedChecks>`"), "exclusion of 9202");
    String lCheck9219 = lChecks.substring(lChecks.indexOf("## 9219 "));
    assertTrue(!lCheck9219.substring(0, lCheck9219.indexOf("\n## ")).contains("<excludedChecks>"), "9219 is mandatory");
  }

  @Test
  void screenshotsExistOnTheWebsite( ) throws IOException {
    String lUsage = Files.readString(SKILL.resolve("references/jma-usage.md"), StandardCharsets.UTF_8);
    java.util.regex.Matcher lLink =
        java.util.regex.Pattern.compile("https://www\\.jeaf-generator\\.io/(images/[\\w.-]+)").matcher(lUsage);
    int lCount = 0;
    while (lLink.find()) {
      lCount++;
      // Only checked if the website is checked out next to this repository.
      Path lImage = Path.of("../jeaf-generator.io").resolve(lLink.group(1));
      if (Files.isDirectory(Path.of("../jeaf-generator.io/images"))) {
        assertTrue(Files.exists(lImage), "screenshot " + lImage);
      }
    }
    assertTrue(lCount >= 18, "screenshot links");
  }

  @Test
  void highlightedControlsLieWithinTheirScreenshot( ) throws IOException {
    String lIndex = Files.readString(SKILL.resolve("screenshots/screenshots.json"), StandardCharsets.UTF_8);
    java.util.regex.Matcher lScreenshot = java.util.regex.Pattern
        .compile("\"([\\w.-]+\\.png)\"\\s*:\\s*\\{[^{]*?\"width\"\\s*:\\s*(\\d+),\\s*\"height\"\\s*:\\s*(\\d+)").matcher(lIndex);
    int lCount = 0;
    while (lScreenshot.find()) {
      lCount++;
      java.awt.image.BufferedImage lImage = javax.imageio.ImageIO.read(SKILL.resolve("screenshots/" + lScreenshot.group(1)).toFile());
      assertTrue(lImage.getWidth() == Integer.parseInt(lScreenshot.group(2)), "width of " + lScreenshot.group(1));
      assertTrue(lImage.getHeight() == Integer.parseInt(lScreenshot.group(3)), "height of " + lScreenshot.group(1));
    }
    assertTrue(lCount > 0, "screenshots");
    java.util.regex.Matcher lBox = java.util.regex.Pattern.compile("\"box\"\\s*:\\s*\\[(\\d+), (\\d+), (\\d+), (\\d+)\\]").matcher(lIndex);
    while (lBox.find()) {
      int lRight = Integer.parseInt(lBox.group(1)) + Integer.parseInt(lBox.group(3));
      int lBottom = Integer.parseInt(lBox.group(2)) + Integer.parseInt(lBox.group(4));
      assertTrue(lRight <= 1750 && lBottom <= 983, "box " + lBox.group());
    }
  }

  @Test
  void taggedValuesNameTheirMavenDefault( ) throws IOException {
    String lStereotype = Files.readString(SKILL.resolve("references/jmm/OpenAPISpecReference.md"), StandardCharsets.UTF_8);
    assertTrue(lStereotype.contains("`openAPISpecReferenceDefaultLocation`"), "Maven default of location");
  }

  @Test
  void pluginManifestNamesTheSkillAndItsIcon( ) throws IOException {
    String lManifest = Files.readString(Path.of("plugin/.claude-plugin/plugin.json"), StandardCharsets.UTF_8);
    assertTrue(lManifest.contains("\"name\": \"jeaf-modeling-skill\""), "plugin name");
    assertTrue(lManifest.contains("\"displayName\": \"JEAF Modeling Skill\""), "display name");
    Matcher lIcon = Pattern.compile("\"icon\": \"\\./([^\"]+)\"").matcher(lManifest);
    assertTrue(lIcon.find() && Files.exists(Path.of("plugin").resolve(lIcon.group(1))), "icon file");
  }
}
