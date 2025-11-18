package efapp;

import efapp.model.*;
import efapp.service.DataStore;
import efapp.service.ReportGenerator;
import efapp.service.StrategyEngine;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

public class MainApp extends Application {

    private DataStore dataStore;
    private List<StudentProfile> students;
    private StudentProfile currentStudent;

    private ComboBox<StudentProfile> studentCombo;
    private TextField newStudentField;

    private VBox questionsBox;
    private List<Question> questions;
    private List<ToggleGroup> answerGroups;
    private List<StrategyItem> strategyCatalog;
    private TextArea resultArea;

    private LineChart<Number, Number> progressChart;
    private ComboBox<ExecutiveSkill> skillCombo;

    @Override
    public void start(Stage primaryStage) {
        dataStore = new DataStore("students.dat");
        students = dataStore.loadAllStudents();

        initQuestions();
        initStrategies();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        root.setTop(createTopBar());
        root.setCenter(createMainTabs());
        root.setBottom(createResultArea());

        Scene scene = new Scene(root, 950, 650);
        primaryStage.setTitle("Executive Function Assessment Tool");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createTopBar() {
        HBox box = new HBox(10);
        box.setPadding(new Insets(10));

        studentCombo = new ComboBox<>(FXCollections.observableArrayList(students));
        studentCombo.setPromptText("Select student profile");
        studentCombo.setPrefWidth(250);
        studentCombo.setOnAction(e -> currentStudent = studentCombo.getValue());

        newStudentField = new TextField();
        newStudentField.setPromptText("Or enter new student name");

        Button createBtn = new Button("Create profile");
        createBtn.setOnAction(e -> createStudent());

        box.getChildren().addAll(new Label("Student:"), studentCombo, newStudentField, createBtn);
        return box;
    }

    private TabPane createMainTabs() {
        TabPane tabPane = new TabPane();

        Tab assessTab = new Tab("Assessment");
        assessTab.setClosable(false);
        assessTab.setContent(createAssessmentPane());

        Tab progressTab = new Tab("Progress");
        progressTab.setClosable(false);
        progressTab.setContent(createProgressPane());

        Tab reportTab = new Tab("Report");
        reportTab.setClosable(false);
        reportTab.setContent(createReportPane());

        tabPane.getTabs().addAll(assessTab, progressTab, reportTab);
        return tabPane;
    }

    private ScrollPane createAssessmentPane() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        questionsBox = new VBox(10);
        answerGroups = new ArrayList<>();

        for (Question q : questions) {
            VBox qBox = new VBox(5);
            qBox.setPadding(new Insets(5));
            qBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 4; -fx-background-radius: 4;");

            Label skillLabel = new Label("Skill: " + q.getSkill().name());
            skillLabel.setStyle("-fx-font-weight: bold;");
            Label qLabel = new Label(q.getText());

            ToggleGroup group = new ToggleGroup();
            answerGroups.add(group);

            qBox.getChildren().addAll(skillLabel, qLabel);

            List<String> opts = q.getOptions();
            for (int i = 0; i < opts.size(); i++) {
                RadioButton rb = new RadioButton(opts.get(i));
                rb.setUserData(i);
                rb.setToggleGroup(group);
                qBox.getChildren().add(rb);
            }

            questionsBox.getChildren().add(qBox);
        }

        Button submitBtn = new Button("Submit assessment");
        submitBtn.setOnAction(e -> submitAssessment());

        container.getChildren().addAll(
                new Label("Answer each question honestly:"),
                questionsBox,
                submitBtn
        );

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private VBox createProgressPane() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        skillCombo = new ComboBox<>();
        skillCombo.getItems().addAll(ExecutiveSkill.values());
        skillCombo.setPromptText("Select skill to view progress");

        Button refreshBtn = new Button("Show chart");
        refreshBtn.setOnAction(e -> updateChart());

        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Assessment attempt");

        NumberAxis yAxis = new NumberAxis(1, 5, 1);
        yAxis.setLabel("Score (1–5)");

        progressChart = new LineChart<>(xAxis, yAxis);
        progressChart.setTitle("Skill progress over time");

        container.getChildren().addAll(
                new Label("Progress tracking"),
                new HBox(10, new Label("Skill:"), skillCombo, refreshBtn),
                progressChart
        );
        return container;
    }

    private VBox createReportPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        Label info = new Label(
                "Generate a printable text report for the current student.\n" +
                "You can open it and use “Print” or “Save as PDF” on macOS."
        );

        Button exportBtn = new Button("Export latest report");
        exportBtn.setOnAction(e -> exportReport());

        box.getChildren().addAll(info, exportBtn);
        return box;
    }

    private VBox createResultArea() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(10));

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefRowCount(10);

        box.getChildren().addAll(new Label("Scores and recommendations:"), resultArea);
        return box;
    }

    private void createStudent() {
        String name = newStudentField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Missing name", "Please enter a student name.");
            return;
        }
        StudentProfile s = new StudentProfile(name);
        students.add(s);
        dataStore.saveAllStudents(students);
        studentCombo.getItems().add(s);
        studentCombo.getSelectionModel().select(s);
        currentStudent = s;
        newStudentField.clear();
    }

    private void submitAssessment() {
        if (currentStudent == null) {
            showAlert("No student selected", "Select or create a student profile first.");
            return;
        }

        Map<ExecutiveSkill, List<Integer>> scoresBySkill = new EnumMap<>(ExecutiveSkill.class);
        Map<String, Integer> answers = new HashMap<>();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            ToggleGroup group = answerGroups.get(i);
            Toggle selected = group.getSelectedToggle();
            if (selected == null) {
                showAlert("Incomplete", "Please answer all questions.");
                return;
            }
            int optionIndex = (int) selected.getUserData();
            int score = q.getScoreForOptionIndex(optionIndex);

            scoresBySkill.computeIfAbsent(q.getSkill(), s -> new ArrayList<>()).add(score);
            answers.put(q.getId(), optionIndex);
        }

        Map<ExecutiveSkill, Integer> finalScores = new EnumMap<>(ExecutiveSkill.class);
        List<SkillScore> skillScoreList = new ArrayList<>();

        for (ExecutiveSkill skill : scoresBySkill.keySet()) {
            List<Integer> list = scoresBySkill.get(skill);
            int sum = 0;
            for (int s : list) {
                sum += s;
            }
            int avg = Math.round((float) sum / list.size());
            finalScores.put(skill, avg);
            skillScoreList.add(new SkillScore(skill, avg));
        }

        AssessmentRecord rec = new AssessmentRecord(LocalDateTime.now(), finalScores, answers);
        currentStudent.addAssessment(rec);
        dataStore.saveAllStudents(students);

        List<Recommendation> recs = StrategyEngine.generateRecommendations(skillScoreList, strategyCatalog);

        StringBuilder sb = new StringBuilder();
        sb.append("Scores:\n");
        for (ExecutiveSkill s : finalScores.keySet()) {
            sb.append("  ").append(s.name()).append(": ").append(finalScores.get(s)).append("\n");
        }
        sb.append("\nStrategies (skills with score \u2264 3):\n");
        if (recs.isEmpty()) {
            sb.append("  All skills at or above threshold.\n");
        } else {
            for (Recommendation r : recs) {
                sb.append("\n").append(r.getSkill().name()).append(":\n");
                if (!r.getStrategy1().isEmpty()) {
                    sb.append("  • ").append(r.getStrategy1()).append("\n");
                }
                if (!r.getStrategy2().isEmpty()) {
                    sb.append("  • ").append(r.getStrategy2()).append("\n");
                }
            }
        }
        resultArea.setText(sb.toString());
    }

    private void updateChart() {
        if (currentStudent == null) {
            showAlert("No student selected", "Select a student first.");
            return;
        }
        ExecutiveSkill skill = skillCombo.getValue();
        if (skill == null) {
            showAlert("No skill selected", "Select a skill to graph.");
            return;
        }
        progressChart.getData().clear();

        List<AssessmentRecord> list = currentStudent.getAssessments();
        if (list.isEmpty()) {
            showAlert("No data", "This student has no assessments yet.");
            return;
        }

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(skill.name());

        int index = 1;
        for (AssessmentRecord rec : list) {
            Integer score = rec.getSkillScores().get(skill);
            if (score != null) {
                series.getData().add(new XYChart.Data<>(index, score));
            }
            index++;
        }
        progressChart.getData().add(series);
    }

    private void exportReport() {
        if (currentStudent == null) {
            showAlert("No student selected", "Select a student first.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save report");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text file", "*.txt")
        );
        chooser.setInitialFileName(
                currentStudent.getName().replaceAll("\\s+", "_") + "_report.txt"
        );

        java.io.File file = chooser.showSaveDialog(null);
        if (file == null) {
            return;
        }

        try {
            ReportGenerator.generateReport(currentStudent, Path.of(file.toURI()));
            showInfo("Report saved", "Report saved to:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Could not save report: " + e.getMessage());
        }
    }

    private void initQuestions() {
        questions = new ArrayList<>();

        questions.add(new Question(
                "Q1",
                ExecutiveSkill.TASK_INITIATION,
                "I start my homework or tasks without a lot of delay.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q2",
                ExecutiveSkill.PLANNING_PRIORITIZATION,
                "Before I begin a big task, I make a plan or list.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q3",
                ExecutiveSkill.ORGANIZATION,
                "My backpack, desk, or digital folders are organized.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q4",
                ExecutiveSkill.TIME_MANAGEMENT,
                "I usually finish assignments on time.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q5",
                ExecutiveSkill.WORKING_MEMORY,
                "I can remember multi-step instructions without repeating them.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q6",
                ExecutiveSkill.GOAL_DIRECTED_PERSISTENCE,
                "I keep working on a goal even when it takes a long time.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q7",
                ExecutiveSkill.SELF_MONITORING,
                "I notice my own mistakes and try to fix them.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q8",
                ExecutiveSkill.EMOTIONAL_CONTROL,
                "When I feel frustrated, I can calm myself and keep working.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q9",
                ExecutiveSkill.FLEXIBILITY,
                "If plans change, I adjust without getting very upset.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));

        questions.add(new Question(
                "Q10",
                ExecutiveSkill.TIME_MANAGEMENT,
                "I know how long common tasks (homework, chores) usually take me.",
                List.of("Almost never", "Sometimes", "Often", "Almost always"),
                List.of(1, 2, 4, 5)
        ));
    }

    private void initStrategies() {
        strategyCatalog = new ArrayList<>();

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.TASK_INITIATION, 1, 3,
                "Set a 5-minute timer and promise yourself to work only until it rings."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.TASK_INITIATION, 1, 3,
                "Prepare materials before you sit down so starting feels easier."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.PLANNING_PRIORITIZATION, 1, 3,
                "Write a short to-do list and mark the top 1–2 priorities."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.PLANNING_PRIORITIZATION, 1, 3,
                "Break large assignments into smaller tasks with mini-deadlines."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.ORGANIZATION, 1, 3,
                "Set a 10-minute daily clean-up time for your workspace."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.ORGANIZATION, 1, 3,
                "Use labels or color codes for folders and notebooks."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.TIME_MANAGEMENT, 1, 3,
                "Use a planner to block specific times for homework and breaks."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.TIME_MANAGEMENT, 1, 3,
                "Estimate how long each task will take and compare to the actual time."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.WORKING_MEMORY, 1, 3,
                "Repeat instructions out loud or in your head right after hearing them."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.WORKING_MEMORY, 1, 3,
                "Write down multi-step directions instead of trying to remember them."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.GOAL_DIRECTED_PERSISTENCE, 1, 3,
                "Set a clear, written goal and keep it visible while you work."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.GOAL_DIRECTED_PERSISTENCE, 1, 3,
                "Use small rewards for finishing each step of a long task."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.SELF_MONITORING, 1, 3,
                "Pause every 10–15 minutes to ask, “Am I on track with the directions?”"
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.SELF_MONITORING, 1, 3,
                "Use a simple checklist to review work before turning it in."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.EMOTIONAL_CONTROL, 1, 3,
                "Practice a calming routine, such as deep breathing, before tests."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.EMOTIONAL_CONTROL, 1, 3,
                "Use a brief movement break when you feel overwhelmed."
        ));

        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.FLEXIBILITY, 1, 3,
                "When plans change, list two new ways to reach the same goal."
        ));
        strategyCatalog.add(new StrategyItem(
                ExecutiveSkill.FLEXIBILITY, 1, 3,
                "Try one small change to your routine each week to build flexibility."
        ));
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
