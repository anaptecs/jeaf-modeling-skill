# Using JEAF Modeling Assistant (JMA)

Task-oriented guide for JEAF Modeling Assistant 1.8.0, the MagicDraw plugin of JEAF. All functions are in the menu
**`JEAF`** of MagicDraw's main menu bar, directly after `Collaborate`. The feature overview is in
[jma/modeling-assistant.md](jma/modeling-assistant.md), all settings in [jma/getting-started.md](jma/getting-started.md),
the changes per version in [jma/release-notes.md](jma/release-notes.md).

## Installation, updates and license

- **Install:** MagicDraw 2022x, 2024x or 2026x, `Help` → `Resource/Plugin Manager`, add the resource location
  `https://www.jeaf-generator.io/distribution/jeaf-modeling-assistant/` ("Add URL ..."), install "JEAF Modeling
  Assistant", restart MagicDraw. Alternatively import the file `jeaf-modeling-assistant-<version>.rdzip`.
- **Updates:** at every start JMA checks for a new version and shows a notification with **Install ...**,
  **Release Notes**, **Skip this version** and **Later**. After Install, MagicDraw has to be restarted. The check can be
  switched off in `JEAF` → `Settings`, page General. Installations up to 1.0.8 used another location and have to be
  updated once manually.
- **License:** the functions for Teamwork Cloud and for JEAF Generator need a license; Settings, update notification,
  Switch Project and the environment check are free. Add the license file (`*.lic`) under `JEAF` → `Settings`, page
  License, **Add License File ...**. Licenses are ordered at jeaf@anaptecs.de. Without license, a function shows a
  message with **License Settings**. Administrators can also provide keys for all users of an installation: file
  `jeaf-license.key` in the MagicDraw installation directory or system property `jeaf.license` (e.g. in
  `magicdraw.properties`). A notification warns 30 days before a license expires.

| Feature group | Functions |
| --- | --- |
| Teamwork Cloud | Create Branch from trunk, window Branches, dialog Open Recent Projects |
| JEAF Generator | Run JEAF Generator, windows Model Lifecycle and ToDo, view JEAF, palette group JEAF, Local Git Changes |

## Setting up JEAF Generator for a model (once per model and machine)

`JEAF` → `Settings`, page **JEAF Generator** (or the button Settings in the window JEAF Generator). The settings are
stored on the local machine and apply to all branches of a Teamwork Cloud project.

1. **XMI export directory:** where JMA exports the model. The Maven projects must read the XMI files from there
   (parameter `xmiDirectory` of the JEAF Generator Maven plugin, see
   [generator/maven-plugin-configuration.md](generator/maven-plugin-configuration.md)). Absolute path or with MagicDraw
   path variables `<VARIABLE>`. If empty, MagicDraw's project option "Eclipse UML2 XMI Output Location" is used.
2. **Directories of the generated files** (defaults `src-gen/main/java`, `src-gen/main/resources`,
   `src-gen/test/java`, `src-gen/test/resources`): only needed for "All generated files" when reverting, set them if
   the Maven projects use other directories.
3. **Java and Maven:** Java home (empty = `JAVA_HOME` or `java` from `PATH`), Maven executable or home (empty = `mvn`
   from `PATH`, `MAVEN_HOME`, `M2_HOME`, Homebrew), optional Maven `settings.xml`, optional Git executable.
4. **Maven Projects** (sub-page): **Add ...** a directory with a `pom.xml`, or **Scan Directory ...** to find all
   top-level Maven projects below a directory; **Rescan** updates them later.
5. **Project Sets** (sub-page): a Project Set lists the Maven projects that have to be built for a model change, in
   build order (e.g. first the API, then the implementation), with the Maven goals (default `clean install`, e.g.
   `install -DskipTests`), the option "Show local Git changes after the run" and the option Active (only active
   Project Sets are offered in the windows).
6. **Check:** checks Java, Maven, the settings file, the export directory and every Maven project, with ✓ / ✗ and
   details. The same check runs before every run.

Option "Check for Git updates before a run" (never, once per hour, once per day = default): before a run JMA fetches
the Git repositories of the Project Set and asks whether to run anyway if there are new commits that aren't local yet.

## Daily workflow: from a model change to the generated code

1. **Change the model** in MagicDraw: new elements with the palette group JEAF, settings in the view JEAF (see below).
2. **Run JEAF Generator:** `JEAF` → `JEAF Generator` → `Run JEAF Generator`, **Ctrl+Shift+X** (macOS **⌘⇧X**) or
   **Run** in the window JEAF Generator, with the Project Set selected left of Run. JMA exports the current model
   including uncommitted changes (once, as Eclipse UML2 v2.x XMI; the previous `*.uml` files in the export directory
   are deleted first) and builds the Maven projects one after another. MagicDraw stays usable; **Stop** ends the run.
3. **Read the result:** the output is colored (errors red, warnings orange); at the end a summary per Maven project and
   BUILD SUCCESS / FAILURE. The first failed build stops the run, later projects are skipped. The search field finds
   text in the output; **Save** saves it as log file, **Open in Window** shows it larger.
4. **Fix the model with Check Results:** `Open Check Results View` or the button Check Results lists the errors and
   warnings of the model checks (code, message, model element; explanations of the codes in
   [checks.md](checks.md)). Double-click or **Show Details**; **Select in Containment Tree** jumps to the element,
   **Usage in Diagrams** lists its diagrams. Per column a quick filter (prefix `!` hides, e.g. `!9180`) and an
   Excel-like filter (values, package tree, text condition), stored per project. A failed Maven build appears with
   code "Maven" and the reason.
5. **Run again** until there are no more errors. Check Results always shows the last run: a fix in the model only
   disappears from the list after the next run.
6. **Review the generated code:** window **Local Git Changes** lists all files of the Project Set that differ from
   the last commit (also after each run, if switched on in the Project Set): double-click for the diff, **Show All
   Diffs**, **Revert ...** with **All generated files** to throw away generated changes (added files are deleted),
   **Pull** (fast-forward only). Line-ending-only changes aren't listed.
7. **Commit** the model in Teamwork Cloud and the code in Git as usual.

## Creating elements with the palette group JEAF

Class diagrams have the group **JEAF** at the end of their palette. Its buttons create the typical elements of a JEAF
model with their JMM stereotypes in one step; the further settings are then made in the view JEAF.

| Button | Creates |
| --- | --- |
| POJO only | Class with «POJO» |
| OpenAPI Type | Class with «POJO» and «OpenAPIType» |
| OpenAPI Data Type | Class with «POJO» and «OpenAPIDataType» |
| Service | Interface with «JEAFService» and «RESTResource» |
| Enumeration | Enumeration with «JEAFEnumeration» and «OpenAPIEnumeration» |
| OpenAPI Spec | Component with «OpenAPI3Specification» |
| OpenAPI Tag | Component with «OpenAPITag» |
| Template Binding | Template binding with «TemplateBindingMultiplicity» |
| OpenAPI Spec Reference | Dependency with «OpenAPISpecReference» |
| Generalization, Dependency | MagicDraw's own relations |

A button is disabled if the project doesn't contain its stereotypes (JMM profile missing or too old) or the diagram is
read-only. Elements created in the containment tree get their stereotypes in the view JEAF instead.

## Modeling with the view JEAF

`JEAF` → `JEAF Generator` → `Open JEAF View` opens the view **JEAF** next to MagicDraw's Properties panel. It follows
the selection in the containment tree and in diagrams and shows the properties that matter for JEAF as a form. Changes
are normal MagicDraw changes (Undo, part of the next commit) as soon as a field is left. Locked elements, elements of
used projects and MagicDraw Reader are read-only (tooltip shows why).

The view JEAF covers the settings needed in most cases. A tagged value that isn't listed here is a special case: set
it in MagicDraw's Specification window (property group **Tags**), see the stereotype in [jmm/index.md](jmm/index.md).

| Element | What the view JEAF sets (stereotypes and tagged values) |
| --- | --- |
| Class | Package, name, parent class ("..."), abstract / final; **OpenAPI:** none, «OpenAPIType», «OpenAPIDataType» or «BeanParam»; **Java:** «POJO» with `hasCustomImplementation`, `customizeGenericBuilder`, `technicalBaseClass`, `suppressSubtypesMapping`; documentation in Markdown |
| Property | Name and default value (drop-down list for enumerations), type ("..."), multiplicity with ordered / unique and the resulting Java declaration, final, transient («Transient»), derived (Java only or Java and OpenAPI); **validations** such as «Size(min = 0, max = 50)», «NotNull», «Pattern», only those that fit the type, changed in a dialog; for properties of a «BeanParam» the REST parameter type («PathParam», «QueryParam», «HeaderParam», «NoRESTParam») and name; documentation |
| Enumeration | Package, name; **OpenAPI:** «OpenAPIEnumeration» with `inline`; **Java:** «JEAFEnumeration» with `hasCustomImplementation`; literals `extensibleEnum` and `hasDynamicLiterals`; documentation |
| Enumeration literal | Name and the value of each attribute of the enumeration (slots), documentation |
| Interface | Package, name, type none / «JEAFService» / «RESTResource» (applies «JEAFService» too); for «RESTResource» `path` or `operationPathPrefix` (exclusive; error icon for a path without leading `/`); applying «RESTResource» sets `produces` and `consumes` to `APPLICATION_JSON` (shown read-only) |
| Operation | Name with the Java signature; for operations of a «RESTResource» or «JEAFService»: HTTP method GET, POST, PUT, PATCH or DELETE (applies «RESTOperation»), `path` with the resulting REST operation below it (e.g. `POST /bookings:createBooking`), `statusCode` (DEFAULT and the 2xx codes); documentation; one tab per parameter and the tab Return with type and multiplicity of the return value |
| Parameter | Name, type ("..."), multiplicity with ordered / unique and the Java declaration, validations; for parameters of a «RESTOperation» the REST parameter type (Body, «PathParam», «QueryParam», «HeaderParam»; BeanParam if the type is a «BeanParam») and name; documentation |
| «OpenAPI3Specification» | Package, name, resource name; packages, REST resources, tags and the specifications it depends on (each changed with "...", dependencies to specifications get «OpenAPISpecReference»); warnings for packages in several specifications and for dependencies that aren't needed; tabs Dependencies and Usages show the tree |
| Compatibility group / info | Compatibility info of the group, base version, go live date, end of life date, first incompatible version, validation groups, linked elements |
| Tab Lifecycle (all supported elements) | Alternate names («Alias»), status none / «BreakingChange» / «JEAFDeprecated» with `since` and description, compatibility group, for properties the validations of the compatibility group |

Not in the view JEAF, so set in the Specification window: for example `produces` / `consumes` other than JSON,
`async` of «RESTOperation», further tagged values of «POJO» such as `readOnly`, `validateOnBuild` or `ofMethod`,
`location` of «OpenAPISpecReference», «Example», «Ignore» and the stereotypes for Maven projects and release notes.

## Deprecations, Breaking Changes and ToDos

- **Model Lifecycle** (`Open Model Lifecycle View`): all elements with «JEAFDeprecated» or «BreakingChange» of the
  project (not of used projects), with description, compatibility group, since and package.
- **ToDo** (`Open ToDo View`): all elements with «ToDo», with the planned changes, description and since.
- Both read the model when opened and with **Refresh**; they don't follow model changes automatically. Filters,
  Show Details, Select in Containment Tree and Usage in Diagrams as in Check Results.

## Teamwork Cloud

- **Create Branch from trunk** (`JEAF` → `Teamwork Cloud`, **Ctrl+Shift+Y** / **⌘⇧Y**): asks only for the name; the
  branch is always created from the latest version of trunk and opened in addition to the current project. Needs the
  permission **Administer Resources** for the project.
- **Branches** (`Open Branches View`): branches of the project with revision, latest commit message, date, author;
  filters **Only active** (last 30 days, configurable on page General) and **Only mine**, search field. Context menu
  **Open Branch**, **Show History**, **Show Branch Changes** (all changes since the branch was created, including
  uncommitted ones, e.g. before a merge) and **Show Local Changes** (only uncommitted changes). Both changes dialogs
  show the changed elements as tree with the changes in diff style, including changed used projects.
- **Open Recent Projects:** dialog at startup to open several recent projects and branches at once (always the latest
  revision); can be switched off.
- **Current Project:** drop-down list in MagicDraw's main toolbar to switch between open projects and branches.
- Merging itself is done with MagicDraw (`Collaborate` → `Merge From`).

## MagicDraw environment

At startup JMA checks Java version (21 or higher), JDK architecture (no emulation, e.g. not x64 under Rosetta on Apple
Silicon), maximum heap (from 4000 MB up to 75 % of the physical memory) and garbage collector (G1, ZGC or Shenandoah),
and while working the heap usage (warning above 85 %). Warnings name the file to change, usually
`<MagicDraw>/bin/magicdraw.properties` (`JAVA_HOME`, `JAVA_ARGS`). All results: `JEAF` → `Settings`, page General.

## Troubleshooting

| Problem | Cause and solution |
| --- | --- |
| A JMA function shows a license message | The feature group isn't licensed: add the license file under `JEAF` → `Settings`, page License. |
| Run JEAF Generator is disabled | No project open, or MagicDraw Reader (it can't export XMI; Settings and Check Results still work). |
| Run opens the settings instead of running | No XMI export directory (neither in the settings nor in MagicDraw's project option), no Project Set, an empty Project Set, or all Project Sets inactive. |
| Run stops right away with ✗ in the check | Java or Maven not found (set Java home / Maven executable), Maven settings file not found, export directory not writable, or a Maven project directory without `pom.xml`. The settings open on the page where it can be fixed. |
| A build fails | The output shows Maven's error; Check Results lists it with code "Maven". Later Maven projects of the Project Set are skipped. Model check errors fail the build of JEAF Generator by default. |
| The generated code doesn't change after a model change | The Maven project doesn't read the XMI from the export directory of JMA (check `xmiDirectory` / model artifact in its `pom.xml`), the code generation for this kind of element isn't switched on in the plugin configuration, or the project isn't in the Project Set. |
| Check Results is empty although the output shows errors | A filter hides them (**Reset Filter**), or the lines aren't model check results (only `[ERROR]` / `[WARNING]` with a check code are listed). |
| Select in Containment Tree beeps | The element isn't found: renamed or deleted since the run, or a name that isn't unique. Run again. With JEAF Generator before 1.32.1 some checks reported the type instead of the property. |
| Model Lifecycle or ToDo doesn't show a change | Click **Refresh**; the windows don't follow model changes. |
| Local Git Changes: "git not found" | Install Git or set the Git executable on page JEAF Generator. On Apple Silicon with an x64 JDK, use a JDK for Apple Silicon or the Git executable `/Library/Developer/CommandLineTools/usr/bin/git`. Git is optional, runs work without it. |
| Pull isn't possible | Only fast-forward is supported: local commits, local changes of pulled files, no upstream branch or missing credentials. Pull in the IDE. |
| Create Branch from trunk fails | "The active project is not a Teamwork Cloud project", a branch with this name already exists, or the permission Administer Resources is missing. |
| No update notification | Switched off on page General, or JMA 1.0.8 or older (update once manually with the new resource location). |
| Positions of the JMA windows are lost | Like MagicDraw's own windows, they are stored in the project's window layout: save the project before closing it. |
| MagicDraw is slow or reports low memory | Follow the hints of the environment check (heap, garbage collector, native JDK). |

## Screenshots

Screenshots of the user guide on jeaf-generator.io. Link the matching one when an answer leads through a JMA window,
view or dialog. Screenshots from before JMA 1.8.0 may differ in details such as the tab bar or table style.

| Function | Screenshot |
| --- | --- |
| Menu `JEAF` | [Menu JEAF in MagicDraw's main menu bar](https://www.jeaf-generator.io/images/jma_menu.png) |
| Installation with Resource/Plugin Manager | [Resource/Plugin Manager with the resource location of JMA](https://www.jeaf-generator.io/images/jma_resource_manager.png) |
| Settings, page JEAF Generator | [Settings, page JEAF Generator](https://www.jeaf-generator.io/images/jma_generator_settings.png) |
| Settings, page Maven Projects (before 1.8.0) | [Settings, page Maven Projects](https://www.jeaf-generator.io/images/jma_maven_projects.png) |
| Settings, page Project Sets | [Settings, page Project Sets](https://www.jeaf-generator.io/images/jma_project_sets.png) |
| View JEAF for a class | [View JEAF with the properties of a class](https://www.jeaf-generator.io/images/jma_jeaf_view.png) |
| View JEAF for an «OpenAPI3Specification» | [View JEAF with the content of an OpenAPI specification](https://www.jeaf-generator.io/images/jma_jeaf_openapi.png) |
| Palette group JEAF | [Palette group JEAF in a class diagram](https://www.jeaf-generator.io/images/jma_palette.png) |
| Run JEAF Generator, output and summary | [Window JEAF Generator](https://www.jeaf-generator.io/images/jma_generator.png) |
| Check Results (before 1.8.0) | [Window Check Results](https://www.jeaf-generator.io/images/jma_check_results.png) |
| Local Git Changes | [Window Local Git Changes](https://www.jeaf-generator.io/images/jma_git_changes.png) |
| Diff of a changed file | [Dialog Local Git Changes with the diff of a file](https://www.jeaf-generator.io/images/jma_git_diff.png) |
| Revert ..., All generated files | [Dialog Revert Local Changes](https://www.jeaf-generator.io/images/jma_git_revert.png) |
| Model Lifecycle (before 1.8.0) | [Window Model Lifecycle](https://www.jeaf-generator.io/images/jma_model_lifecycle.png) |
| ToDo (before 1.8.0) | [Window ToDo](https://www.jeaf-generator.io/images/jma_todo.png) |
| Teamwork Cloud branches (before 1.8.0) | [Window Branches](https://www.jeaf-generator.io/images/jma_branches.png) |
| Show Branch Changes | [Dialog Changes on Branch](https://www.jeaf-generator.io/images/jma_branch_changes.png) |
| Open Recent Projects | [Dialog Open Recent Projects](https://www.jeaf-generator.io/images/jma_open_recent_projects.png) |
