# JEAF Modeling Skill

An [Agent Skill](https://agentskills.io) that helps AI assistants such as GitHub Copilot and Claude with UML modeling
in MagicDraw for [JEAF Generator](https://www.jeaf-generator.io) and with the MagicDraw plugin
[JEAF Modeling Assistant](https://www.jeaf-generator.io/modeling-assistant) (JMA).

With the skill, the assistant can:

- explain how to model services, REST APIs, OpenAPI specifications, POJOs, Bean Validation and Maven projects,
  step by step in MagicDraw,
- tell which stereotypes and tagged values of the JEAF Generator Meta Model (JMM) to use and what they mean,
- explain check results and error codes of JEAF Generator (e.g. `[9219]`) and how to fix them in the model,
- answer questions about JMA and about UML and MagicDraw in general,
- if you allow it, read the XMI export of your model to answer questions about concrete elements.

The skill contains the JMM documentation, the UML modeling guide, the check messages and the JMA documentation, so the
assistant doesn't need access to the internet.

## Installation

Download `jeaf-modeling-skill-<version>.zip` from the [releases](../../releases) and unpack it, or copy the directory
[`jeaf-modeling-skill`](jeaf-modeling-skill) of this repository. The directory must keep its name `jeaf-modeling-skill`.

| Assistant | For one project (in the Git repository of the project) | For all your projects |
| --- | --- | --- |
| GitHub Copilot (VS Code, Visual Studio, JetBrains, Copilot CLI, Copilot cloud agent) | `.github/skills/jeaf-modeling-skill` | `~/.copilot/skills/jeaf-modeling-skill` |
| Claude Code | `.claude/skills/jeaf-modeling-skill` | `~/.claude/skills/jeaf-modeling-skill` |
| Claude (claude.ai, Claude Desktop) | | Upload `jeaf-modeling-skill-plugin-<version>.zip` under Customize → Plugins → Add → Upload plugin; it is shown as "JEAF Modeling Skill". Code execution has to be switched on under Settings → Capabilities. |

For Claude the release also contains `jeaf-modeling-skill-plugin-<version>.zip`, a Claude plugin with the same skill.
Uploading the skill ZIP under Customize → Skills works as well, but the skill is then shown as "Jeaf modeling skill".

Copilot also reads skills from `.claude/skills`, so one copy in a project serves both. The assistant uses the skill
automatically when a question is about modeling with JEAF; in VS Code `/skills` shows the installed skills.

Skills in a project directory are shared with everyone who works on the project. Commit them if the whole team should
use the same version.

## Reading the model

The assistant reads the model only if you allow it. It reads the XMI files that MagicDraw exports for JEAF Generator
(`File` → `Export To` → `Eclipse UML2 (v2.x) XMI File` up to `(v5.x)`, or `Run JEAF Generator` in JMA) and never
changes them. The
content it reads becomes part of the conversation with the AI provider.

By default, the assistant asks once per conversation. To decide this for a project, add one of these lines to the
instructions of the project (`AGENTS.md`, `.github/copilot-instructions.md` or `CLAUDE.md`):

```
JEAF model access: allowed
JEAF model access: ask
JEAF model access: denied
```

Reading the model needs Java 11 or higher: the skill queries the XMI files with
[`scripts/ModelQuery.java`](jeaf-modeling-skill/scripts/ModelQuery.java), a single Java file without dependencies.

## Versions

The documentation in the skill reflects the JMM, JEAF Generator and JMA versions listed in
[`references/versions.md`](jeaf-modeling-skill/references/versions.md). Update the skill when you update JEAF Generator.

## Maintenance

The files in `jeaf-modeling-skill/references` are generated, except `uml-magicdraw.md`. Don't edit them; change the sources
and generate again:

| Source | Repository |
| --- | --- |
| JMM profile with the documentation of all stereotypes and tagged values | `jeaf-generator-meta-model`, file `jeaf-meta-model/xmi/JMM.profile.uml` |
| Check messages and error codes | `jeaf-generator-messages`, file `JEAFGeneratorMessages.xml` |
| UML modeling guide, JMA documentation, Maven plugin configuration | `jeaf-generator.io` |

With the three repositories checked out next to this one, run with JDK 17 or higher in the root of this repository:

```
java tools/GenerateReferences.java
```

Other locations can be passed with `--website <dir>`, `--jmm <file>` and `--messages <file>`.

Content the skill deliberately doesn't cover (stereotypes, tagged values, pages, sections and checks) is
configured at the top of `tools/GenerateReferences.java`. `SkillStructureTest` checks that none of it ends up in the
skill.

`mvn clean install` compiles `ModelQuery.java` for Java 11, runs the tests (model queries against a small XMI model
in `src/test/resources/model`, link conversion of the generator, structure and links of the skill directory) and
builds `target/jeaf-modeling-skill-<version>.zip`.

A release is started with the workflow **Maven Release Build** (release version and tag, e.g. `v1.0.0`). It tags the
release, sets the next development version and creates a draft GitHub release with the ZIP. Write the release notes in
the draft and publish it.

## License

[Apache License 2.0](LICENSE)

## Trademarks

MagicDraw, Cameo, Teamwork Cloud, CATIA and No Magic are trademarks or registered trademarks of Dassault Systèmes or
its subsidiaries. GitHub Copilot is a trademark of GitHub, Inc., Claude is a trademark of Anthropic PBC. This project is
not affiliated with or endorsed by these companies.
