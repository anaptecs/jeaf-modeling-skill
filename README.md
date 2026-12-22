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

### Claude (claude.ai, Claude Desktop, Claude Code)

This repository is a plugin marketplace. Add it once, then new versions of the plugin "JEAF Modeling Skill" come with
every release.

- **Claude app:** Customize → Plugins → Add → Add marketplace with `https://github.com/anaptecs/jeaf-modeling-skill`,
  then install "JEAF Modeling Skill". Code execution has to be switched on under Settings → Capabilities.
- **Claude Code:** `/plugin marketplace add anaptecs/jeaf-modeling-skill`, then
  `/plugin install jeaf-modeling-skill@jeaf`. To get new versions automatically, switch on auto-update for the
  marketplace `jeaf` under `/plugin` → Marketplaces.
- **Team and Enterprise plans:** an owner can sync this repository for the whole organization; members then get every
  new version without doing anything.

Without the marketplace, upload `jeaf-modeling-skill-plugin-<version>.zip` from the [releases](../../releases) under
Customize → Plugins → Add → Upload plugin. A plugin uploaded this way isn't updated; upload the next version again.

### GitHub Copilot (VS Code, Visual Studio, JetBrains, Copilot CLI, Copilot cloud agent)

Download `jeaf-modeling-skill-<version>.zip` from the [releases](../../releases) and unpack it, or copy the directory
[`plugin/skills/jeaf-modeling-skill`](plugin/skills/jeaf-modeling-skill). The directory must keep its name.

| For one project (in the Git repository of the project) | For all your projects |
| --- | --- |
| `.github/skills/jeaf-modeling-skill` | `~/.copilot/skills/jeaf-modeling-skill` |

We recommend the project directory: committed to the project, the whole team uses the same version and gets new
versions with Git. With GitHub CLI 2.90 or higher (`gh skill`, in preview) the skill can also be installed with
`gh skill install anaptecs/jeaf-modeling-skill jeaf-modeling-skill` and updated with `gh skill update --all`.

Copilot also reads skills from `.claude/skills`. The assistant uses the skill automatically when a question is about
modeling with JEAF; in VS Code `/skills` shows the installed skills.

## Choosing the AI model

The skill works best with capable models. It was tested with Claude Opus 5.5 and Claude Sonnet 5.5, which used the
skill for all test questions and answered them reliably. Small models such as Claude Haiku 5.5 sometimes answer from
general knowledge without the skill or skip details; with them, ask for the skill explicitly ("use the JEAF modeling
skill"). With
GitHub Copilot, choose a comparable model in the model picker.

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
[`scripts/ModelQuery.java`](plugin/skills/jeaf-modeling-skill/scripts/ModelQuery.java), a single Java file without dependencies.

## Versions

The documentation in the skill reflects the JMM, JEAF Generator and JMA versions listed in
[`references/versions.md`](plugin/skills/jeaf-modeling-skill/references/versions.md). Update the skill when you update JEAF Generator.

## Maintenance

The files in `plugin/skills/jeaf-modeling-skill/references` are generated, except `uml-magicdraw.md` and
`jma-usage.md`, which are written by hand (`jma-usage.md` describes the released version of JEAF Modeling Assistant
and has to be updated with each of its releases). Don't edit them; change the sources
and generate again:

| Source | Repository |
| --- | --- |
| JMM profile with the documentation of all stereotypes and tagged values | `jeaf-generator-meta-model`, file `jeaf-meta-model/xmi/JMM.profile.uml` |
| Check messages and error codes | `jeaf-generator`, module `jeaf-generator-messages`, file `JEAFGeneratorMessages.xml` |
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
builds `target/jeaf-modeling-skill-<version>.zip` (the skill) and
`target/jeaf-modeling-skill-plugin-<version>.zip` (the Claude plugin). The test cases for evaluations of the skill are
in `evals/`.

A release is started with the workflow **Maven Release Build** (release version and tag, e.g. `v1.0.0`). It sets the
version of the plugin, tags the release, sets the next development version and creates a draft GitHub release with
both ZIPs. Write the release notes in
the draft and publish it.

## License

[Apache License 2.0](LICENSE)

## Trademarks

MagicDraw, Cameo, Teamwork Cloud, CATIA and No Magic are trademarks or registered trademarks of Dassault Systèmes or
its subsidiaries. GitHub Copilot is a trademark of GitHub, Inc., Claude is a trademark of Anthropic PBC. This project is
not affiliated with or endorsed by these companies.
