# Camel Up

## Rules of the Game
- See the [gamerules.md](./gamerules.md) document

## Quickstart for Playing the Game

Download and unzip the latest realease

Open a Commandline within the `cameldown-camelup` folder and execute the following commands:

**Start the Admin-Client with Server**
- Windows: `admin-with-server.bat`
- Unix: `./admin-with-server.sh`

After starting the server on the default port (62263), click on *New Lobby* to create a new lobby for players.

**Start one Engine**
- Windows:`engine.bat`
- Unix: `./engine.sh`

Engines will automatically connect to *localhost:62263*.

**Start the Player-Client**
- Windows: `engine.bat`
- Unix: `./engine.sh`

**Start the Observer-Client**
- Windows: `observer.bat`
- Unix: `./observer.bat`

Use the ip and port of the server you want to connect to, in this case *localhost:62263*.

When players are connected to the server,
use the Admin client to assign them to a game with *Add Player(s)*.
Start the game by selecting it and clicking on *Start Lobby*.

## Quickstart for Development

### Setup

- Clone the project and open it in IntelliJ IDEA
- In the Project Explorer, right click `camelup/pom.xml` and select `Add as Maven Project`
  ![Maven Project](dokumentation/add-as-maven-project.png)
- Use the Intellij Run Configurations to start the specified App or run the Tests
  ![Run Configurations](dokumentation/run-configurations.png)

### Coding Conventions

Check that Intellij is using our Code Conventions `Settings -> Editor -> Code Style -> Java -> Scheme: Project`

- ![Code Conventions](dokumentation/project-code-conventions.png)

To automatically apply our Code Conventions when saving a file, go to `Settings -> Tools -> Actions on Save`
and check the marked checkboxes.

- ![Save Actions](dokumentation/save-actions.png)

### Commit Conventions

- Use present-tense, imperative-style sentences
- Headline: Sums up important change in Title Case. Max. 50 Characters.
- Leave the line after the headline empty.
- Description (optional): Contains information about why a change was made, when necessary. Max. 80 Characters.
- Co-Authored-By (optional): Mentions developer who contributed to the commit.
  Every co-author gets their own "Co-Authored-By" line.

Example:

```
Add File to Directory

Because xyz.                      

Co-Authored-By: Max Mustermann <maxmustermann@mail.upb.de>
Co-Authored-By: Sabine Musterfrau <sabinemusterfrau@mail.upb.de>
```

### Branch naming conventions

General:

- Branch names should not contain upper-case character.
- A minus/hyphen/dash (`-`) should be used instead of an underscore (`_`).
- only ASCII characters, in particular no umlauts like `ä`, `ö`, `ü`.

The main branches are `main` and `dev`.
`dev` stands for "development" is used to make code available for other teams/featues.
`main` is updated for formal submissions like weekly stundenzettel,
and `main` gets updates from `dev`, if we have a really good version of the software on `dev`.
`dev` gets regularly updates from `main`, so that the folder structure doesn’t diverges between `main` and `dev`.

Then we have feature branches like:

- `feat/game-logic`
- `feat/ui`
- ...

or similar. The names of these should start with `feat/`.

Furthermore, we have thrown-away shortly-living branches, whose names start with names of us developers,
for example:

- `chris/update-readme`
- `jake/impl-dice-throw`

I.e. everybody has their own namespace for their stuff.
Everybody can do on their branches what ever they wants, for example force-pushing (`git push --force`),
an operation, which can delete commits.

If you want to work with multiple people on a branch, create a feature branch `feat/⟨branch name⟩` (where ⟨branch name⟩
is to be replace by the branch name),
even though this might be a very small feature.

### Deleting Branches

When creating merge requests you can check the checkbox "Delete branch on merge".

To delete a branch locally do:

```bash
git branch --delete ⟨branch name⟩
```

for example `git branch --delete ole/update-readme`.

To delete it on the server do:

```
git push origin --delete ⟨branch name⟩
```

for example `git push origin --delete ole/update-readme`, or use the Web-GUI.

If a branch was deleted on server, and you want to delete the corresponding `origin/...` branch locally,
you can run:

```bash
# to only see, what was deleted
git fetch origin --prune --dry-run

# to actually do it
git fetch origin --prune
```

Only branches whose names start with `origin/` will be deleted, not the ones without.

### UI Development

- To develop with javaFX and get a live preview of the ui, it is necessary to install `Scene Builder` and integrate it
  into Intellij.
  [Guide](https://www.jetbrains.com/help/idea/opening-fxml-files-in-javafx-scene-builder.html)

### Create an executable jar

#### Intellij

- Use the run configuration `Build Jar's`
- Or alternatively, open Intellij Maven overview and run `camelup (root) -> Lifecycle -> package`
- It creates executable jar files for each project in their corresponding module's `target` folder. (Folder may be not
  visible in Intellij)
  ![Mvn Package](dokumentation/mvn-package.png)

#### Terminal

Alternatively, if you have maven installed, you can build from the commandline: `mvn:package` within
the [camelup](camelup) folder.

#### Build Plugins and Jar Dependencies Explained

All modules except `observer` are using the `maven-assembly-plugin`,
which is configured in such way that they will create a fat jar called <module-name>-<version>.jar
containing all dependencies in their target folder.
> ⚠️
> Because Observer uses the Maven Shade Plugin (for JavaFX) for building, it will
> produce a file called `observer-<version>-shaded.jar` containing all dependencies.
> (This is the file you want to run). The other jar without 'shaded' the in name, doesn't contain all dependencies and
> should be ignored.

### Running the jar

Use `java -jar <name>.jar` from the terminal (same folder as the jar) to execute

### Generating Test-Reports

- Use the run configuration `Generate Test-Report`
- Or alternatively, Open Intellij Maven overview and run `camelup (root) -> Lifecycle -> verify` to create the Jacoco
  Test Report.
- The report for all configured Maven modules will be in `camelup/report/target/site/index.html`.
- Open `index.html` in the browser to view the report.
- The purpose of the report module is to aggregate each module's test report.
  All listed dependencies of this module will be included in the aggregated report.

### Generating Classes from Json Schema

- If a new interface version from the interface committee gets published, create a new folder with your version as name
  f.e. "v2" in `camelup/interface-definition/src/main/resources/game/schema/<your-version>`
- Copy the new json schema files in this folder
- Edit the run configuration `Generate Interface Definition Classes v1`, set your version as argument and run it
- Now you will have the generated classes
  in `camelup/interface-definition/src/main/java/cameldown.camelup.interfacedefinition/game/<your-version>`
- Customize the classes to your needs
