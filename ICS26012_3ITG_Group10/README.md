# CPU & Disk Scheduling Simulator in Java

ICS26012 – Operating Systems | Alternative Assessment | Section 3ITG | Group 10

**Repository:** https://github.com/REPLACE-WITH-LEADER-USERNAME/ICS26012_3ITG_Group10  ← replace with your real link

| Member | Role | Algorithm | File |
|---|---|---|---|
| Arden | Leader | Priority (Non-preemptive) | `src/ics26012/group10/cpu/PriorityNP.java` |
| Gerome | Documentation Lead | Shortest Remaining Time First (SRTF) | `src/ics26012/group10/cpu/SRTF.java` |
| Luis | Video Lead | SCAN | `src/ics26012/group10/disk/Scan.java` |
| Faith | Testing Lead | C-SCAN | `src/ics26012/group10/disk/CScan.java` |

## Requirements

- **Java 8 or newer** (JRE or JDK). The program is compiled for Java 8 and was tested with JDK 21.
- Windows, macOS or Linux. No database, no internet connection and no external libraries are needed.
- Uses only the Java standard library (Swing for the user interface).

## How to run

1. Check that Java is installed: open Command Prompt or Terminal and type `java -version`.
2. Double-click `Scheduling_Simulator_3ITG_Group10.jar`,
   **or** open Command Prompt/Terminal in this folder and type:

   ```
   java -jar Scheduling_Simulator_3ITG_Group10.jar
   ```

3. Choose an algorithm from the main menu, enter the data (or click **Load Sample Data**), then click **Run Simulation**.

## How to run in Eclipse

1. Eclipse: **File → Import → General → Existing Projects into Workspace → Next**.
2. Choose **Select archive file**, browse to `SourceCode.zip`, make sure **ICS26012_3ITG_Group10** is ticked, click **Finish**.
3. In the Package Explorer open `src → ics26012.group10 → Main.java`, right-click it → **Run As → Java Application**.
4. To run the tests: right-click `test → ics26012.group10.test → TestRunner.java` → **Run As → Java Application**.
   The Console should end with `RESULT: 25 passed, 0 failed`.

The project uses the workspace's default JRE (Java 8 or newer). Do not add a `module-info.java` file.

## How to build from the source code

```
javac -d out -sourcepath src src/ics26012/group10/Main.java
java -cp out ics26012.group10.Main
```

To build the JAR again:

```
jar cfe Scheduling_Simulator_3ITG_Group10.jar ics26012.group10.Main -C out .
```

## How to run the tests (test log, Appendix C)

```
javac -d out -sourcepath src src/ics26012/group10/Main.java
javac -d out -cp out test/ics26012/group10/test/TestRunner.java
java -cp out ics26012.group10.test.TestRunner
```

It runs every practice problem and prints PASS/FAIL for each one. Expected result: `25 passed, 0 failed`.

## Project structure

```
src/ics26012/group10/
  Main.java                  starts the program
  cpu/
    Process.java             one process (PID, arrival, burst, priority)
    GanttBlock.java          one block of the Gantt chart
    CpuScheduler.java        shared interface for CPU algorithms
    CpuResult.java           computes CT, TAT, WT, RT, averages, utilization, throughput
    SRTF.java                Shortest Remaining Time First      (Gerome)
    PriorityNP.java          Priority, non-preemptive           (Arden)
  disk/
    DiskScheduler.java       shared interface for disk algorithms
    DiskResult.java          records the head path; computes total and average seek
    Scan.java                SCAN                               (Luis)
    CScan.java               C-SCAN                             (Faith)
  input/
    InputValidator.java      checks every input and gives clear messages  (Faith)
    ValidationException.java
  data/
    SampleData.java          practice problem sets for Load Sample Data   (Faith)
    GroupInfo.java           group details for the About screen
  ui/                        screens only (no algorithm logic here)
    MainFrame.java           main menu and screen switching
    CpuModulePanel.java      CPU input/output screen
    DiskModulePanel.java     disk input/output screen
    GanttChartPanel.java     draws the Gantt chart                (Gerome)
    HeadPathPanel.java       draws the graph of the head's path   (Luis)
    AboutDialog.java, ModuleHeader.java, StatTile.java, FlatButton.java, Theme.java
test/ics26012/group10/test/
  TestRunner.java            expected vs actual for every practice problem (Faith)
```

## Conventions followed (Section 4.3)

- Time starts at 0 in whole units; idle CPU time is shown in the Gantt chart; context-switch time is 0.
- Ties: earlier arrival first, then the lower PID (the process listed first in the table).
- Lower priority number = higher priority; no aging.
- SRTF preempts only if the new process's remaining time is strictly less than the running one's.
- Turnaround = Completion − Arrival; Waiting = Turnaround − Burst; Response = First CPU time − Arrival;
  Utilization = busy time ÷ total time × 100; Throughput = processes ÷ total time.
- Cylinders run from 0 to N−1 (default N = 200). Head movement = sum of |next − current|.
- Duplicate requests are served one after the other (zero movement).
- SCAN and C-SCAN always travel to the physical end of the disk in their starting direction.
  The C-SCAN return jump is counted in the total and shown as a dashed line.
- Average seek distance = total head movement ÷ number of requests.
