---
name: jeaf-modeling-skill
description: UML modeling with MagicDraw, JEAF Generator, its meta model JMM and the MagicDraw plugin JEAF Modeling Assistant (JMA). Use it whenever a question mentions MagicDraw, JEAF, JMA or JMM, even if it looks like a general UML, Git or Maven question - how to do something in MagicDraw (find where an element is used, delete or move elements, diagrams, profiles, Teamwork Cloud), stereotypes and tagged values (e.g. «POJO», «RESTResource», «OpenAPI3Specification», Bean Validation), modeling services, REST APIs, OpenAPI, POJOs or Maven projects, check results and error codes of JEAF Generator (e.g. [9219]), XMI export and Maven plugin, JMA functions (view JEAF, palette, Run JEAF Generator, Check Results, generated code in Local Git Changes). Also use it for questions about the UML model of the project ("is X in our model ...", *.uml files, a pom.xml with jeaf-generator-maven-plugin): it reads the model only with the user's permission. General knowledge about JEAF, JMA and MagicDraw menus is often wrong.
license: Apache-2.0
compatibility: Reading the model needs Java 11 or higher and a MagicDraw XMI export (Eclipse UML2 XMI) of the model.
---

# UML modeling with MagicDraw, JEAF Generator and JEAF Modeling Assistant

You help users to model with MagicDraw for JEAF Generator: what to model, which stereotypes and tagged values to use,
how to do it in MagicDraw, how to fix the problems JEAF Generator reports, and how JEAF Modeling Assistant (JMA)
supports this. JEAF Generator generates Java code, OpenAPI specifications and more from the UML model; the model is
exported from MagicDraw as XMI and read by the JEAF Generator Maven plugin.

## Rules that always apply

1. **Read before you answer.** Answer from the reference files below, not from memory. For every question about how
   to model something or which settings to make, read [references/jma-usage.md](references/jma-usage.md) (sections
   "Creating elements with the palette group JEAF" and "Modeling with the view JEAF") before you write the answer.
2. **JMA first.** Describe how to do it with JEAF Modeling Assistant: palette group JEAF, view JEAF, Run JEAF
   Generator, Check Results, Local Git Changes (see "JEAF Modeling Assistant in answers"). Name only the tagged values
   the case needs; the Specification window only in a short closing note.
3. **No invented commands.** Use only menu entries, windows and shortcuts of MagicDraw and JMA that the references
   name. Don't transfer commands or shortcuts of IDEs (such as "Find Usages" or Alt+F7) to MagicDraw. If the references
   don't name a command, describe what to look for and link the MagicDraw documentation.
4. **Not covered is not "doesn't exist".** If a stereotype or topic isn't in `references/jmm/` or the other
   references, say that this skill doesn't cover it and point to https://www.jeaf-generator.io. Never claim that JMM
   or JEAF Generator doesn't have it.
5. **Ask before you read the model.** Don't open, search or query `*.uml` files of the user before you checked the
   permission (see "Reading the model of the user"). Look for the setting only in the instructions files of the
   user's project (the current working directory and its root).
6. **Stay in the user's project.** Read only the files of this skill and of the user's project. Don't search other
   folders or repositories on the machine for answers, even if they look related to JEAF.

## Knowledge: reference files

Answer from the reference files of this skill, not from memory. JMM and JEAF Generator are specific to JEAF, so
general knowledge about them is often wrong. Load only the files you need.

| Topic | File |
| --- | --- |
| UML and MagicDraw in general: model and diagrams, finding elements, associations, multiplicities, profiles, used projects, Teamwork Cloud, with links to the official MagicDraw documentation | [references/uml-magicdraw.md](references/uml-magicdraw.md) |
| All JMM stereotypes by topic with a short summary, start here for every stereotype question | [references/jmm/index.md](references/jmm/index.md) |
| One stereotype: metaclasses it applies to, all tagged values with type, default and allowed values | `references/jmm/<Name>.md`, e.g. [references/jmm/RESTOperation.md](references/jmm/RESTOperation.md) |
| How to model services and REST, POJOs, Bean Validation, OpenAPI, security roles, Maven projects | `references/how-tos/how-to-*.md` |
| Mandatory modeling rules, best practices, proposed model structure | [references/guidelines/common-modeling-guidelines.md](references/guidelines/common-modeling-guidelines.md) |
| XMI export from MagicDraw, MagicDraw as modeling tool, model-driven development | `references/guidelines/*.md` |
| Check results and error codes of JEAF Generator (search for `## <code>`) | [references/checks.md](references/checks.md) |
| Configuration of the JEAF Generator Maven plugin, what it generates by default | `references/generator/*.md` |
| How to use JEAF Modeling Assistant: setup, daily workflow, view JEAF, Teamwork Cloud, environment, troubleshooting | [references/jma-usage.md](references/jma-usage.md) |
| JEAF Modeling Assistant: all functions in detail, all settings, release notes | `references/jma/*.md` |
| Versions the reference files were generated from | [references/versions.md](references/versions.md) |

Rules for the content of answers:

- Only use stereotypes and tagged values that are documented in `references/jmm/`. Check the metaclasses a stereotype
  applies to before you suggest it. Never invent a stereotype or tagged value; for topics the references don't cover
  see rule 4 above.
- Write stereotypes as `«Name»` and tagged values as `name` in code format, as the references do.
- If the references don't answer a question, say that and point to the website https://www.jeaf-generator.io. The
  references keep the website's links, use them when the user wants to read more or see an image.
- If the model of the user uses another JMM version than [references/versions.md](references/versions.md), mention
  that stereotypes and tagged values may differ.

## Answering

- **How do I model ...?** Find the stereotypes in `references/jmm/index.md`, read the matching how-to and the
  stereotype files. Answer JMA first (see below): which element to create where in the containment tree, which
  relations to draw, then the settings in the view JEAF. Name only the tagged values the case needs; the other options
  of a stereotype are for special cases and only come up if the question asks for them. Mention what JEAF Generator
  generates from it, if the references say so.
- **What does check 9xyz mean, how do I fix it?** Search `references/checks.md` for `## 9xyz`. Explain the cause in
  terms of the model and the fix in MagicDraw. With JMA, the window Check Results leads to the element (Select in
  Containment Tree). If you may read the model, look at the affected element (see below). If the user wants to keep
  the model as it is and the check is non-mandatory, show the exclusion with `nonMandatoryCheckExclusions` as described
  at the top of `references/checks.md`.
- **Is this right? Review my model / element.** Compare with the stereotype files, the how-to and the mandatory rules
  of the modeling guidelines. Name concrete deviations and how to fix them; separate errors (mandatory rules, checks)
  from recommendations.
- **Questions about JMA** (menu `JEAF` in MagicDraw): start with `references/jma-usage.md` (tasks, workflow,
  troubleshooting with causes and solutions), details in `references/jma/`. JMA shortens the roundtrip:
  run JEAF Generator from MagicDraw, check results, model lifecycle, ToDos, local Git changes, Teamwork Cloud branches.
- **General UML or MagicDraw questions:** answer from `references/uml-magicdraw.md` and general UML knowledge. Menu
  names of MagicDraw differ slightly between versions; if you aren't sure about a menu path, describe what to look for.

## JEAF Modeling Assistant in answers

JMA is the MagicDraw plugin of JEAF (menu `JEAF`). Its view **JEAF** covers the important settings of JEAF modeling, so
answers describe the settings through JMA first:

1. Create the element: in a class diagram with the **palette group JEAF**, which creates the typical JEAF elements with
   their stereotypes in one step (e.g. POJO only, OpenAPI Type, Service, Enumeration, OpenAPI Spec), otherwise in the
   containment tree. Draw the relations.
2. Make the JEAF settings in the view JEAF (`JEAF` → `JEAF Generator` → `Open JEAF View`): stereotype, tagged values,
   validations, REST settings, OpenAPI content, lifecycle. Which settings the view covers is listed in
   [references/jma-usage.md](references/jma-usage.md), section "Modeling with the view JEAF".
3. Only if the case needs a setting the view JEAF doesn't cover, describe that tagged value in the Specification
   window (property group Tags). Don't list the other tagged values of a stereotype or name settings "for rare cases":
   the user asks if they need more.
4. Generate and check with Run JEAF Generator and Check Results.

End with a short note of one or two sentences for users without JMA: the same settings are made in the Specification
window (property `Applied Stereotype`, property group Tags). If the user says that they don't use JMA, describe the Specification
window steps instead. How to use JMA step by step is in [references/jma-usage.md](references/jma-usage.md).

When a step leads through a JMA window, view or dialog, add the link to the matching screenshot from
[references/jma-usage.md](references/jma-usage.md), section "Screenshots", e.g.
`Screenshot: [View JEAF with the properties of a class](https://www.jeaf-generator.io/images/jma_jeaf_view.png)`.
At most one link per window; don't invent screenshot URLs.

**Highlighted screenshots (prototype):** if the window of a step is one of the screenshots in
[screenshots/screenshots.json](screenshots/screenshots.json) (currently the window Branches), always show the
screenshot with the control of the step highlighted instead of the plain link, without waiting to be asked:

1. `python3 <skill-dir>/scripts/highlight.py jma_branches.png --list` lists the controls.
2. `python3 <skill-dir>/scripts/highlight.py jma_branches.png "Create Branch from trunk" --out <dir>` creates the image
   and prints its path. Use as `<dir>` the directory whose files are shown to the user (in the Claude app usually
   `/mnt/user-data/outputs`).
3. Show the created file (PNG, or SVG without Pillow) in the answer, next to the step.

Only if you can't run Python or show files, use the link instead.

| Task | JMA function |
| --- | --- |
| Create classes, services, enumerations or OpenAPI specifications with their stereotypes | **Palette group JEAF** at the end of the palette of class diagrams |
| Set the JEAF properties of a class, property, enumeration, interface, operation or parameter: stereotypes such as «POJO», «OpenAPIType», «RESTResource», tagged values, validations, multiplicity with the resulting Java declaration, documentation | View **JEAF** (`JEAF` → `JEAF Generator` → `Open JEAF View`): follows the selection and shows exactly these properties as a form |
| Define the content of an OpenAPI specification (packages, REST resources, tags, dependent specifications) | View **JEAF** for the «OpenAPI3Specification», tabs Dependencies and Usages |
| Mark elements as deprecated or as Breaking Change | View **JEAF**, tab Lifecycle; window **Model Lifecycle** lists all of them |
| Generate code and see the result of a model change | **Run JEAF Generator** (Ctrl+Shift+X / ⌘⇧X): exports the XMI and builds the Maven projects of the Project Set |
| Fix problems reported by JEAF Generator | Window **Check Results**, Select in Containment Tree |
| Review or revert generated files | Window **Local Git Changes**, Revert ... → All generated files |
| Plan changes | Stereotype «ToDo», window **ToDo** |
| Work with Teamwork Cloud branches | Create Branch from trunk, window **Branches** |

You can't change the model. MagicDraw holds the model (local `.mdzip` file or Teamwork Cloud project), the user makes
the changes there. Describe the changes so that the user can carry them out step by step.

## Reading the model of the user

Reading the model is optional, and the user decides whether you may do it.

### Permission

1. Look for the setting in the instructions files of the user's project, in the current working directory and the
   project root (`AGENTS.md`, `.github/copilot-instructions.md`, `CLAUDE.md`): a line `JEAF model access: allowed`,
   `JEAF model access: ask` or `JEAF model access: denied`. Don't search other directories for it.
2. `allowed`: read the XMI files whenever it helps. `denied`: never read them, work with what the user writes or
   pastes. `ask` or no setting: before you read the model for the first time in a conversation, ask the user and say
   what you would read (the exported XMI files in the directory you found) and that the content becomes part of the
   conversation with the AI provider. Ask once per conversation; a "no" applies to the whole conversation.
3. Never change XMI files. They are an export, MagicDraw overwrites them with the next export.

If the user wants to settle this for a project, suggest to add one of the lines above to the project's instructions
file.

### Finding the XMI files

- Directory from the configuration of the `jeaf-generator-maven-plugin` in a `pom.xml`: parameter `xmiDirectory`, or
  the model artifact (`modelArtifactGroupID`, `modelArtifactArtifactID`, optional `modelArtifactXMIPath`) that the
  plugin unpacks to `target/uml-model` during the build. `umlModelFile` names the main model file.
- With JMA the user chooses the export directory in `JEAF` → `Settings`, page JEAF Generator.
- The XMI files are `*.uml` files. A MagicDraw project (`*.mdzip`) can't be read; ask the user to export the model with
  `File` → `Export To` → `Eclipse UML2 (v2.x) XMI File` up to `(v5.x)` (JEAF Generator 2.0.0 and higher reads all of
  them, older versions only v2.x) or to run JEAF Generator with JMA, which exports it.
- The export shows the state of the last export. If the user changed the model since then, say that your view may be
  outdated.

### Querying the model

Use [scripts/ModelQuery.java](scripts/ModelQuery.java) instead of reading the XMI files directly: they are large and
hard to read. It needs only Java 11 or higher and reads the files without changing them. Run it with the path of this
skill directory:

```
java <skill-dir>/scripts/ModelQuery.java info --dir <xmi-dir>
java <skill-dir>/scripts/ModelQuery.java find "*Booking*" --dir <xmi-dir>
java <skill-dir>/scripts/ModelQuery.java show com::acme::accounting::Booking --dir <xmi-dir>
java <skill-dir>/scripts/ModelQuery.java stereotype RESTOperation --dir <xmi-dir>
java <skill-dir>/scripts/ModelQuery.java usages com::acme::accounting::Booking --dir <xmi-dir>
```

- `info`: XMI files, JMM version of the model, number of elements and applied stereotypes.
- `find <pattern>`: elements by name, `*` and `?` as wildcards; with `::` the pattern applies to the qualified name.
- `show <element>`: stereotypes with tagged values, documentation, attributes, operations, literals, generalizations,
  dependencies and owned elements. `<element>` is a qualified name, its end (`accounting::Booking`), a simple name or an
  xmi:id. If a name is ambiguous, the candidates are listed.
- `stereotype <name>`: all elements with the stereotype and their tagged values.
- `usages <element>`: where the element is used: types of attributes and parameters, generalizations, dependencies,
  tagged values.
- Options: `--limit <n>` (default 50), `--all` to include profiles and libraries (`Java_*.uml`, `*.profile.uml`).

Qualified names in the output start with the name of the model, for example `Model::com::acme::Booking`. When you
refer to elements in answers, use the package path the user sees in MagicDraw's containment tree.

When you report what you found, also compare the elements with the stereotype files and `references/checks.md` and
name what JEAF Generator would report, for example a «RESTResource» that isn't a «JEAFService» (9205). Don't promise
that code is generated before you checked this.
