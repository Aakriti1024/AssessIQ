#!/usr/bin/env python3
"""Generate AssessIQ mini project report PDF (final improved version)."""

from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import inch
from reportlab.platypus import (
    ListFlowable,
    ListItem,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)

OUT = Path(__file__).resolve().parent / "AssessIQ_Mini_Project_Report.pdf"
DESKTOP_OUT = Path.home() / "Desktop" / "AssessIQ_Mini_Project_Report_Final.pdf"


def styles():
    base = getSampleStyleSheet()
    return {
        "cover_course": ParagraphStyle(
            "cover_course", parent=base["Normal"], fontName="Times-Bold",
            fontSize=14, alignment=TA_CENTER, spaceAfter=4, leading=17,
        ),
        "cover_sub": ParagraphStyle(
            "cover_sub", parent=base["Normal"], fontName="Times-Roman",
            fontSize=11, alignment=TA_CENTER, spaceAfter=4, leading=14,
        ),
        "cover_title": ParagraphStyle(
            "cover_title", parent=base["Normal"], fontName="Times-Bold",
            fontSize=20, alignment=TA_CENTER, spaceBefore=10, spaceAfter=4, leading=24,
        ),
        "cover_body": ParagraphStyle(
            "cover_body", parent=base["Normal"], fontName="Times-Roman",
            fontSize=11, alignment=TA_CENTER, leading=14, spaceAfter=2,
        ),
        "h1": ParagraphStyle(
            "h1", parent=base["Heading1"], fontName="Times-Bold",
            fontSize=14, spaceBefore=4, spaceAfter=8, leading=18,
            textColor=colors.HexColor("#111111"),
        ),
        "h2": ParagraphStyle(
            "h2", parent=base["Heading2"], fontName="Times-Bold",
            fontSize=12, spaceBefore=9, spaceAfter=4, leading=15,
            textColor=colors.HexColor("#222222"),
        ),
        "h3": ParagraphStyle(
            "h3", parent=base["Heading3"], fontName="Times-Bold",
            fontSize=11, spaceBefore=7, spaceAfter=3, leading=14,
        ),
        "body": ParagraphStyle(
            "body", parent=base["Normal"], fontName="Times-Roman",
            fontSize=11, leading=15, alignment=TA_JUSTIFY, spaceAfter=6,
        ),
        "bullet": ParagraphStyle(
            "bullet", parent=base["Normal"], fontName="Times-Roman",
            fontSize=11, leading=14, leftIndent=4, spaceAfter=2,
        ),
        "toc": ParagraphStyle(
            "toc", parent=base["Normal"], fontName="Times-Roman",
            fontSize=11, leading=16, spaceAfter=1,
        ),
        "toc_h": ParagraphStyle(
            "toc_h", parent=base["Normal"], fontName="Times-Bold",
            fontSize=11, leading=16, spaceBefore=3, spaceAfter=1,
        ),
        "center": ParagraphStyle(
            "center", parent=base["Normal"], fontName="Times-Italic",
            fontSize=10, alignment=TA_CENTER, textColor=colors.HexColor("#555555"),
            spaceBefore=2, spaceAfter=8,
        ),
        "table_cell": ParagraphStyle(
            "table_cell", parent=base["Normal"], fontName="Times-Roman",
            fontSize=9, leading=12,
        ),
        "table_head": ParagraphStyle(
            "table_head", parent=base["Normal"], fontName="Times-Bold",
            fontSize=9, leading=12,
        ),
        "caption": ParagraphStyle(
            "caption", parent=base["Normal"], fontName="Times-Bold",
            fontSize=10, alignment=TA_CENTER, spaceBefore=2, spaceAfter=8, leading=12,
        ),
        "code": ParagraphStyle(
            "code", parent=base["Normal"], fontName="Courier",
            fontSize=7.5, leading=9.5, leftIndent=2, spaceBefore=2, spaceAfter=2,
            backColor=colors.HexColor("#f5f5f5"),
        ),
        "code_title": ParagraphStyle(
            "code_title", parent=base["Normal"], fontName="Times-Bold",
            fontSize=10.5, spaceBefore=8, spaceAfter=3, leading=13,
        ),
    }


def code_block(title, code, s):
    return [
        Paragraph(title, s["code_title"]),
        Preformatted(code.strip("\n"), s["code"], maxLineLength=92),
        Spacer(1, 4),
    ]


def bullets(items, style):
    return ListFlowable(
        [ListItem(Paragraph(i, style), leftIndent=10, value="•") for i in items],
        bulletType="bullet",
        start="•",
        leftIndent=16,
        bulletFontName="Times-Roman",
        bulletFontSize=11,
        spaceBefore=0,
        spaceAfter=4,
    )


def numbered(items, style):
    return ListFlowable(
        [ListItem(Paragraph(i, style), leftIndent=10) for i in items],
        bulletType="1",
        leftIndent=16,
        bulletFontName="Times-Roman",
        bulletFontSize=11,
        spaceBefore=0,
        spaceAfter=4,
    )


def make_table(headers, rows, col_widths, s):
    data = [[Paragraph(f"<b>{h}</b>", s["table_head"]) for h in headers]]
    for row in rows:
        data.append([Paragraph(str(c), s["table_cell"]) for c in row])
    t = Table(data, colWidths=col_widths, repeatRows=1)
    t.setStyle(
        TableStyle(
            [
                ("GRID", (0, 0), (-1, -1), 0.5, colors.black),
                ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#eeeeee")),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 4),
                ("RIGHTPADDING", (0, 0), (-1, -1), 4),
                ("TOPPADDING", (0, 0), (-1, -1), 4),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
            ]
        )
    )
    return t


def fig_box(caption, s, note="Insert diagram / screenshot here"):
    box = Table(
        [[Paragraph(f"<i>{note}</i>", s["center"])]],
        colWidths=[6.2 * inch],
        rowHeights=[1.35 * inch],
    )
    box.setStyle(
        TableStyle(
            [
                ("BOX", (0, 0), (-1, -1), 0.8, colors.black),
                ("ALIGN", (0, 0), (-1, -1), "CENTER"),
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                ("BACKGROUND", (0, 0), (-1, -1), colors.HexColor("#fafafa")),
            ]
        )
    )
    return [Spacer(1, 4), box, Paragraph(caption, s["caption"])]


def add_page_number(canvas, doc):
    canvas.saveState()
    page = canvas.getPageNumber()
    if page > 1:
        canvas.setFont("Times-Roman", 10)
        canvas.drawCentredString(A4[0] / 2, 0.55 * inch, str(page))
    canvas.restoreState()


def build():
    s = styles()
    story = []

    # COVER
    story.append(Spacer(1, 0.25 * inch))
    story.append(Paragraph("UCS553: Enterprise Web Application", s["cover_course"]))
    story.append(Paragraph("Mini Project Report", s["cover_sub"]))
    story.append(Spacer(1, 0.28 * inch))
    story.append(Paragraph("AssessIQ", s["cover_title"]))
    story.append(Paragraph("Adaptive Online Assessment Platform", s["cover_sub"]))
    story.append(Spacer(1, 0.35 * inch))
    story.append(Paragraph("Under the Guidance of", s["cover_body"]))
    story.append(Spacer(1, 0.08 * inch))
    story.append(Paragraph("<b>Dr. Chinu</b>", s["cover_body"]))
    story.append(Paragraph("Assistant Professor", s["cover_body"]))
    story.append(Paragraph("Thapar Institute of Engineering and Technology", s["cover_body"]))
    story.append(Spacer(1, 0.4 * inch))
    story.append(Paragraph("Submitted By:", s["cover_body"]))
    story.append(Spacer(1, 0.12 * inch))

    submit_data = [
        [Paragraph("<b>Roll Number</b>", s["table_head"]), Paragraph("<b>Student Name</b>", s["table_head"])],
        [Paragraph("1024030388", s["table_cell"]), Paragraph("Inder", s["table_cell"])],
        [Paragraph("1024030390", s["table_cell"]), Paragraph("Aakriti", s["table_cell"])],
        [Paragraph("1024030391", s["table_cell"]), Paragraph("Shruti", s["table_cell"])],
    ]
    t = Table(submit_data, colWidths=[2.1 * inch, 2.5 * inch])
    t.setStyle(
        TableStyle(
            [
                ("GRID", (0, 0), (-1, -1), 0.6, colors.black),
                ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#eeeeee")),
                ("ALIGN", (0, 0), (-1, -1), "CENTER"),
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                ("LEFTPADDING", (0, 0), (-1, -1), 6),
                ("RIGHTPADDING", (0, 0), (-1, -1), 6),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
            ]
        )
    )
    story.append(t)
    story.append(Spacer(1, 0.4 * inch))
    story.append(Paragraph("Computer Science and Engineering Department", s["cover_body"]))
    story.append(Paragraph("Thapar Institute of Engineering and Technology, Patiala", s["cover_body"]))
    story.append(Spacer(1, 0.22 * inch))
    story.append(
        Paragraph(
            "In Partial Fulfilment of the Requirements for the Degree of<br/>"
            "Bachelor of Engineering in Computer Engineering",
            s["cover_body"],
        )
    )
    story.append(Spacer(1, 0.22 * inch))
    story.append(Paragraph("Thapar Institute of Engineering and Technology, Patiala", s["cover_body"]))
    story.append(Spacer(1, 0.15 * inch))
    story.append(Paragraph("November 2026", s["cover_body"]))
    story.append(PageBreak())

    # TOC
    story.append(Paragraph("Table of Contents", s["h1"]))
    toc = [
        ("toc_h", "Abstract"),
        ("toc_h", "Chapter 1: Introduction"),
        ("toc", "1.1 Introduction to the Project"),
        ("toc", "1.2 Problem Statement"),
        ("toc", "1.3 Objectives of the Project"),
        ("toc", "1.4 Scope of the Project"),
        ("toc_h", "Chapter 2: System Design"),
        ("toc", "2.1 System Architecture"),
        ("toc", "2.2 Use Case Diagram"),
        ("toc", "2.3 Class Diagram"),
        ("toc", "2.4 Activity Diagram"),
        ("toc", "2.5 Database Design / ER Diagram"),
        ("toc", "2.6 Module Description"),
        ("toc_h", "Chapter 3: Implementation"),
        ("toc", "3.1 Technologies and Tools Used"),
        ("toc", "3.2 Project Structure / Package Structure"),
        ("toc", "3.3 Description of Classes and Interfaces"),
        ("toc", "3.4 Implementation of Major Modules"),
        ("toc", "3.5 Exception Handling"),
        ("toc", "3.6 Collection Framework Usage"),
        ("toc", "3.7 Database Connectivity"),
        ("toc", "3.8 Important Code Snippets"),
        ("toc_h", "Chapter 4: Results and Screenshots"),
        ("toc", "4.1 Main Application Screen"),
        ("toc", "4.2 Functional Screenshots"),
        ("toc", "4.3 Input and Output Demonstrations"),
        ("toc", "4.4 Error Handling Demonstrations"),
        ("toc_h", "Conclusion"),
        ("toc_h", "References"),
        ("toc_h", "List of Figures"),
        ("toc_h", "List of Tables"),
    ]
    for key, text in toc:
        prefix = "&nbsp;&nbsp;&nbsp;&nbsp;" if key == "toc" else ""
        story.append(Paragraph(prefix + text, s[key]))
    story.append(PageBreak())

    story.append(Paragraph("List of Figures", s["h1"]))
    for item in [
        "Figure 2.1 Three-tier system architecture of AssessIQ",
        "Figure 2.2 UML Use Case Diagram of AssessIQ",
        "Figure 2.3 UML Class Diagram of AssessIQ backend domain model",
        "Figure 2.4 Student Adaptive Examination Activity Diagram",
        "Figure 2.5 Entity–Relationship Diagram of AssessIQ",
        "Figure 4.1 Login page of AssessIQ",
        "Figure 4.2 Admin dashboard",
        "Figure 4.3 Teacher question bank",
        "Figure 4.4 Create and manage assessment page",
        "Figure 4.5 Teacher analytics",
        "Figure 4.6 Student dashboard",
        "Figure 4.7 Exam page",
        "Figure 4.8 Result page",
    ]:
        story.append(Paragraph(item, s["toc"]))
    story.append(PageBreak())

    story.append(Paragraph("List of Tables", s["h1"]))
    for item in [
        "Table 2.1 Actors and major use cases",
        "Table 2.2 organizations table",
        "Table 2.3 users table",
        "Table 2.4 questions table",
        "Table 2.5 question_options table",
        "Table 2.6 assessments table",
        "Table 2.7 assessment_questions table",
        "Table 2.8 exam_attempts table",
        "Table 2.9 student_answers table",
        "Table 2.10 adaptive_question_deliveries table",
        "Table 2.11 Important database constraints",
        "Table 3.1 Technologies and tools used",
        "Table 3.2 Backend package structure",
        "Table 3.3 Important classes and responsibilities",
        "Table 3.4 Exception handling scenarios",
        "Table 4.1 Input and output demonstrations",
        "Table 4.2 Error handling demonstrations",
    ]:
        story.append(Paragraph(item, s["toc"]))
    story.append(PageBreak())

    # ABSTRACT
    story.append(Paragraph("Abstract", s["h1"]))
    story.append(
        Paragraph(
            "AssessIQ is a full-stack online assessment platform built for academic and training "
            "organizations. The system provides separate dashboards for admin, teacher and student users. "
            "Teachers can create a question bank of multiple-choice questions, prepare assessments, attach "
            "questions and publish them for students. Students can attempt adaptive examinations in which "
            "the difficulty of the next question depends on whether the previous answer was correct or wrong. "
            "After submission, the platform calculates scores automatically and shows a detailed review of "
            "correct and incorrect answers.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "The admin module allows monitoring of users, assessments and recent attempts. Teacher accounts "
            "created through signup remain pending until approved by the admin. The application is developed "
            "using React for the frontend and Spring Boot with MySQL for the backend. JWT authentication and "
            "role-based access control are used to keep the system secure. Overall, AssessIQ covers the "
            "complete assessment cycle from quiz creation to result analysis in a practical and usable form.",
            s["body"],
        )
    )
    story.append(PageBreak())

    # CHAPTER 1
    story.append(Paragraph("Chapter 1: Introduction", s["h1"]))
    story.append(Paragraph("1.1 Introduction to the Project", s["h2"]))
    story.append(
        Paragraph(
            "Online examinations have become an important part of education and skill evaluation. Many "
            "existing systems only offer fixed question papers and limited feedback. They also give less "
            "control over who can create assessments and how results are reviewed. AssessIQ was developed to "
            "provide a cleaner and more complete solution for organization-based online testing.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "The platform supports three roles. Teachers manage questions and assessments. Students take "
            "adaptive quizzes and view detailed results. The admin manages users and approves teacher "
            "registration requests. The system is designed as a multi-tenant application, so data belonging "
            "to one organization remains separate from another.",
            s["body"],
        )
    )

    story.append(Paragraph("1.2 Problem Statement", s["h2"]))
    story.append(Paragraph("Traditional online quiz systems generally face these problems:", s["body"]))
    story.append(
        bullets(
            [
                "Same question set for every student, with no change based on performance",
                "Weak or incomplete feedback after submission",
                "No proper approval process for teacher accounts",
                "Difficulty in managing users and assessments across organizations",
                "Limited analytics for teachers to understand student performance",
            ],
            s["bullet"],
        )
    )
    story.append(
        Paragraph(
            "AssessIQ is designed to reduce these problems by combining adaptive question delivery, "
            "automatic scoring, detailed answer review, teacher analytics and admin-controlled teacher approval.",
            s["body"],
        )
    )

    story.append(Paragraph("1.3 Objectives of the Project", s["h2"]))
    story.append(
        numbered(
            [
                "To build a secure web-based assessment system with admin, teacher and student roles",
                "To allow teachers to create MCQ questions, prepare assessments and publish them",
                "To conduct adaptive examinations where difficulty changes after each answer",
                "To calculate marks automatically and show correct as well as wrong answers",
                "To provide teacher analytics for attempts, averages and score distribution",
                "To allow admin to approve teacher signup requests and monitor organization activity",
            ],
            s["bullet"],
        )
    )

    story.append(Paragraph("1.4 Scope of the Project", s["h2"]))
    story.append(
        Paragraph(
            "<b>Included:</b> authentication and signup, admin dashboard, teacher question bank, assessment "
            "creation and publishing, adaptive student exam flow, result history, answer review, teacher "
            "analytics, JWT-based security and organization-level data separation.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "<b>Not included:</b> live video proctoring, payment gateway, AI question generation, and a native "
            "mobile application. The current version supports MCQ questions only, though the website is "
            "responsive for laptop and phone browsers.",
            s["body"],
        )
    )
    story.append(PageBreak())

    # CHAPTER 2
    story.append(Paragraph("Chapter 2: System Design", s["h1"]))
    story.append(Paragraph("2.1 System Architecture", s["h2"]))
    story.append(Paragraph("AssessIQ uses a three-tier architecture:", s["body"]))
    story.append(
        bullets(
            [
                "<b>Presentation layer:</b> React single-page application for admin, teacher and student dashboards",
                "<b>Application layer:</b> Spring Boot backend exposing REST APIs and containing business logic",
                "<b>Data layer:</b> MySQL database managed using Flyway migrations",
            ],
            s["bullet"],
        )
    )
    story.append(
        Paragraph(
            "The frontend communicates with the backend through the <font face='Courier'>/api</font> path. "
            "In development, Vite proxies these requests to the Spring Boot server on port 8080. After login, "
            "every protected request carries a JWT token so that the backend can identify the user and role.",
            s["body"],
        )
    )
    story.extend(fig_box("Figure 2.1: Three-tier system architecture of AssessIQ", s,
                         "React → Spring Boot REST APIs → MySQL"))

    story.append(Paragraph("2.2 Use Case Diagram", s["h2"]))
    story.append(Paragraph("The main actors and use cases of AssessIQ are summarized below.", s["body"]))
    story.append(
        make_table(
            ["Actor", "Use Cases"],
            [
                ["Admin", "Login; view organization overview; approve/reject teacher registration; monitor assessments and exam attempts"],
                ["Teacher", "Signup (PENDING); login; manage question bank; search/filter questions; create DRAFT assessment; attach questions; publish assessment; view analytics"],
                ["Student", "Signup (active); login; view published assessments; start/resume exam; answer adaptive MCQs; submit exam; view result history and answer review"],
            ],
            [1.2 * inch, 5.0 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 2.1: Actors and major use cases", s["caption"]))
    story.append(Paragraph("<b>Important relationships:</b>", s["body"]))
    story.append(
        bullets(
            [
                "Protected actions ≪include≫ Login",
                "Teacher Signup depends on Admin Approve Teacher",
                "Start Exam ≪include≫ Adaptive Question Delivery",
                "Submit Exam ≪include≫ Automatic Scoring",
                "View Result ≪include≫ Answer Review",
            ],
            s["bullet"],
        )
    )
    story.extend(fig_box("Figure 2.2: UML Use Case Diagram of AssessIQ", s,
                         "Actors: Admin, Teacher, Student | System: AssessIQ"))

    story.append(Paragraph("2.3 Class Diagram", s["h2"]))
    story.append(
        Paragraph(
            "Important backend entities are Organization, User, Assessment, Question, QuestionOption, "
            "AssessmentQuestion, ExamAttempt, StudentAnswer and AdaptiveQuestionDelivery. A user belongs to "
            "one organization and has a role of ADMIN, TEACHER or STUDENT. An assessment contains many "
            "questions through the assessment_questions mapping. An exam attempt stores one student's try at "
            "an assessment, while student_answers stores selected options. Adaptive deliveries track which "
            "questions were given during the attempt.",
            s["body"],
        )
    )
    story.extend(fig_box("Figure 2.3: UML Class Diagram of AssessIQ backend domain model", s,
                         "Organization, User, Question, Assessment, ExamAttempt and related entities"))

    story.append(Paragraph("2.4 Activity Diagram", s["h2"]))
    story.append(Paragraph("Student adaptive examination flow:", s["body"]))
    story.append(
        numbered(
            [
                "Student logs in and opens the dashboard",
                "Student selects a published assessment and starts it",
                "System creates a new attempt or resumes an in-progress attempt",
                "Next question is selected using adaptive difficulty logic",
                "Student submits an answer and receives the next question",
                "Exam ends on completion, manual finish, or timer expiry",
                "System calculates score and shows detailed answer review",
            ],
            s["bullet"],
        )
    )
    story.extend(fig_box("Figure 2.4: Student Adaptive Examination Activity Diagram", s,
                         "Student | System swimlanes with decision nodes"))

    story.append(Paragraph("2.5 Database Design / ER Diagram", s["h2"]))
    story.append(
        Paragraph(
            "AssessIQ uses nine main tables. Foreign keys maintain relationships between tables. Unique "
            "constraints prevent duplicate emails within an organization and prevent the same question from "
            "being delivered twice in one attempt.",
            s["body"],
        )
    )
    story.extend(fig_box("Figure 2.5: Entity–Relationship Diagram of AssessIQ", s,
                         "organizations, users, questions, assessments, attempts, answers"))

    story.append(Paragraph("2.5.1 Database Schema Tables", s["h3"]))

    schema_tables = [
        ("Table 2.2: organizations table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["name", "VARCHAR(150)", "NOT NULL"],
             ["slug", "VARCHAR(100)", "NOT NULL, UNIQUE"],
             ["created_at", "TIMESTAMP", "Default CURRENT_TIMESTAMP"],
             ["updated_at", "TIMESTAMP", "Auto update on modification"],
         ]),
        ("Table 2.3: users table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["organization_id", "BIGINT", "FK → organizations(id), NOT NULL"],
             ["full_name", "VARCHAR(150)", "NOT NULL"],
             ["email", "VARCHAR(255)", "NOT NULL"],
             ["password_hash", "VARCHAR(255)", "NOT NULL (BCrypt hash)"],
             ["role", "ENUM", "ADMIN / TEACHER / STUDENT"],
             ["approval_status", "ENUM", "PENDING / APPROVED / REJECTED"],
             ["is_active", "BOOLEAN", "Default TRUE"],
             ["created_at", "TIMESTAMP", "Default CURRENT_TIMESTAMP"],
             ["updated_at", "TIMESTAMP", "Auto update on modification"],
         ]),
        ("Table 2.4: questions table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["organization_id", "BIGINT", "FK → organizations(id)"],
             ["created_by", "BIGINT", "FK → users(id)"],
             ["question_text", "TEXT", "NOT NULL"],
             ["difficulty", "ENUM", "EASY / MEDIUM / HARD"],
             ["marks", "INT", "NOT NULL, CHECK (marks > 0)"],
             ["created_at", "TIMESTAMP", "Default CURRENT_TIMESTAMP"],
             ["updated_at", "TIMESTAMP", "Auto update on modification"],
         ]),
        ("Table 2.5: question_options table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["question_id", "BIGINT", "FK → questions(id), ON DELETE CASCADE"],
             ["option_text", "TEXT", "NOT NULL"],
             ["is_correct", "BOOLEAN", "Default FALSE"],
         ]),
        ("Table 2.6: assessments table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["organization_id", "BIGINT", "FK → organizations(id)"],
             ["created_by", "BIGINT", "FK → users(id)"],
             ["title", "VARCHAR(200)", "NOT NULL"],
             ["description", "TEXT", "Optional description"],
             ["duration_minutes", "INT", "NOT NULL, CHECK (> 0)"],
             ["total_marks", "INT", "Default 0, CHECK (≥ 0)"],
             ["status", "ENUM", "DRAFT / PUBLISHED / CLOSED"],
             ["start_time", "DATETIME", "Optional"],
             ["end_time", "DATETIME", "Optional; must be after start_time"],
         ]),
        ("Table 2.7: assessment_questions table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["assessment_id", "BIGINT", "FK → assessments(id), CASCADE"],
             ["question_id", "BIGINT", "FK → questions(id)"],
             ["question_order", "INT", "NOT NULL, CHECK (> 0)"],
             ["created_at", "TIMESTAMP", "Default CURRENT_TIMESTAMP"],
         ]),
        ("Table 2.8: exam_attempts table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["assessment_id", "BIGINT", "FK → assessments(id)"],
             ["student_id", "BIGINT", "FK → users(id)"],
             ["status", "VARCHAR(20)", "IN_PROGRESS / SUBMITTED"],
             ["started_at", "TIMESTAMP", "Default CURRENT_TIMESTAMP"],
             ["submitted_at", "TIMESTAMP", "NULL until submission"],
             ["score", "INT", "NULL or ≥ 0"],
         ]),
        ("Table 2.9: student_answers table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["attempt_id", "BIGINT", "FK → exam_attempts(id)"],
             ["question_id", "BIGINT", "FK → questions(id)"],
             ["selected_option_id", "BIGINT", "FK → question_options(id)"],
             ["answered_at", "TIMESTAMP", "Default CURRENT_TIMESTAMP"],
         ]),
        ("Table 2.10: adaptive_question_deliveries table",
         ["Field", "Type", "Constraints / Description"],
         [
             ["id", "BIGINT", "Primary Key, Auto Increment"],
             ["attempt_id", "BIGINT", "FK → exam_attempts(id)"],
             ["question_id", "BIGINT", "FK → questions(id)"],
             ["delivery_order", "INT", "Order of delivery in the attempt"],
             ["delivered_at", "DATETIME", "Time when question was shown"],
             ["answered_at", "DATETIME", "NULL until answered"],
         ]),
    ]

    for caption, headers, rows in schema_tables:
        story.append(make_table(headers, rows, [1.7 * inch, 1.5 * inch, 3.0 * inch], s))
        story.append(Paragraph(caption, s["caption"]))

    story.append(
        make_table(
            ["Constraint", "Purpose"],
            [
                ["UNIQUE(organization_id, email)", "Same email cannot register twice in one organization"],
                ["UNIQUE(attempt_id, question_id) in deliveries", "Same question cannot be delivered twice in one attempt"],
                ["Assessment status = PUBLISHED", "Only published assessments are visible to students"],
                ["Attempt status = SUBMITTED", "Retake of the same assessment is blocked"],
                ["Teacher approval_status = APPROVED", "Teacher can log in only after admin approval"],
            ],
            [2.6 * inch, 3.6 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 2.11: Important database constraints and purpose", s["caption"]))

    story.append(Paragraph("2.6 Module Description", s["h2"]))
    story.append(
        bullets(
            [
                "<b>Authentication module:</b> login, signup, JWT creation and role-based routing",
                "<b>Admin module:</b> organization overview and teacher approval actions",
                "<b>Teacher module:</b> question bank, assessment creation, attach/publish flow and analytics",
                "<b>Student module:</b> available quizzes, adaptive exam, timer, submission and result review",
            ],
            s["bullet"],
        )
    )
    story.append(PageBreak())

    # CHAPTER 3
    story.append(Paragraph("Chapter 3: Implementation", s["h1"]))
    story.append(Paragraph("3.1 Technologies and Tools Used", s["h2"]))
    story.append(
        make_table(
            ["Layer", "Technology / Tool and Purpose"],
            [
                ["Frontend", "React builds dashboards. Vite supports builds. React Router handles navigation. Recharts is used for analytics charts."],
                ["Backend", "Java 21 with Spring Boot. Spring Security manages auth. Spring Data JPA simplifies database access."],
                ["Database", "MySQL stores application data. Flyway applies versioned SQL migrations."],
                ["Security", "JWT tokens after login. Passwords stored using BCrypt hashing."],
                ["Tools", "Maven for backend builds, npm for frontend packages, VS Code for development."],
            ],
            [1.2 * inch, 5.0 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 3.1: Technologies and tools used in AssessIQ", s["caption"]))

    story.append(Paragraph("3.2 Project Structure / Package Structure", s["h2"]))
    story.append(
        make_table(
            ["Package / Layer", "Responsibility"],
            [
                ["controller", "REST endpoints for auth, admin, teacher and student APIs"],
                ["service", "Business logic: adaptive selection, scoring, analytics, approval"],
                ["repository", "Spring Data JPA interfaces for database access"],
                ["entity", "JPA entities mapped to MySQL tables"],
                ["dto", "Request and response data transfer objects"],
                ["security", "JWT filter and token generation/validation"],
                ["config", "Security configuration, CORS and exception handling"],
            ],
            [1.5 * inch, 4.7 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 3.2: Backend package structure", s["caption"]))
    story.append(
        Paragraph(
            "The frontend is split into auth, admin, teacher and student pages, with shared API and "
            "authentication helper files. The backend root package is <font face='Courier'>com.assessiq</font>.",
            s["body"],
        )
    )

    story.append(Paragraph("3.3 Description of Classes and Interfaces", s["h2"]))
    story.append(
        make_table(
            ["Class / Service", "Responsibility"],
            [
                ["AuthService / JwtService", "Register, login, JWT generation and validation"],
                ["QuestionService / AssessmentService", "Question bank and assessment create/attach/publish"],
                ["AdaptiveQuestionSelectionService", "Selects next exam question by difficulty"],
                ["ExamSubmissionService / StudentResultService", "Scoring and detailed answer review"],
                ["TeacherAnalyticsService", "Attempt counts, averages and score lists"],
                ["AdminService", "Organization overview and teacher approve/reject"],
            ],
            [2.4 * inch, 3.8 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 3.3: Important classes and their responsibilities", s["caption"]))

    story.append(Paragraph("3.4 Implementation of Major Modules", s["h2"]))
    story.append(
        Paragraph(
            "<b>Authentication:</b> Students can register and log in immediately. Teachers register with "
            "pending approval status and remain inactive until the admin approves them. Login returns a JWT "
            "containing user id, role and organization id.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "<b>Assessment management:</b> A teacher first creates questions with four options and one correct "
            "answer. Then an assessment is created in DRAFT state. Questions are attached in order, total marks "
            "are calculated on publish, and only published assessments become visible to students.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "<b>Adaptive exam:</b> After each answer, the system increases difficulty on a correct response and "
            "decreases it on a wrong response. It then selects an undelivered question matching the target "
            "difficulty. Option order is shuffled. After final submission, retakes are blocked.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "<b>Scoring and review:</b> On submit, the system checks each saved answer against the correct "
            "option and adds question marks for correct responses. The result page shows score, percentage, "
            "correct count, wrong count and a question-wise review.",
            s["body"],
        )
    )

    story.append(Paragraph("3.5 Exception Handling", s["h2"]))
    story.append(
        Paragraph(
            "AssessIQ handles errors in a simple and consistent way so that the frontend can show clear "
            "messages to the user. Invalid input is checked using annotations such as @NotBlank and @Email. "
            "Business rule failures are returned as HTTP responses with a status code and a short message.",
            s["body"],
        )
    )
    story.append(Paragraph("3.5.1 Types of Errors Handled", s["h3"]))
    story.append(
        bullets(
            [
                "<b>Validation errors:</b> missing or invalid fields in login, signup or form requests",
                "<b>Authentication errors:</b> wrong password, missing JWT token, or expired token",
                "<b>Authorization errors:</b> user tries to open a page or API not allowed for their role",
                "<b>Business rule errors:</b> duplicate registration, unapproved teacher login, retake after submit",
            ],
            s["bullet"],
        )
    )
    story.append(Paragraph("3.5.2 How Errors Are Returned", s["h3"]))
    story.append(
        Paragraph(
            "A global handler class ApiExceptionHandler converts exceptions into JSON responses with "
            "status (HTTP code) and message (short explanation). For validation failures, the first field "
            "error message is returned with status 400. For business failures, services throw "
            "ResponseStatusException with codes such as 401, 403 or 409.",
            s["body"],
        )
    )
    story.append(Paragraph("3.5.3 Common Exception Scenarios", s["h3"]))
    story.append(
        make_table(
            ["Scenario", "Status", "Handling"],
            [
                ["Missing/invalid form fields", "400", "Bean validation returns field error message"],
                ["Invalid login credentials", "401", "Login rejected; JWT is not issued"],
                ["Missing or invalid JWT", "401", "Protected API request is rejected"],
                ["Unapproved teacher login", "403", "Teacher inactive until admin approval"],
                ["Student opens another student's result", "403", "Ownership check blocks the request"],
                ["Wrong role accessing admin/teacher page", "403", "Role-based security blocks access"],
                ["Duplicate email in same organization", "409", "Registration rejected (unique constraint)"],
                ["Retake after exam submitted", "409", "New attempt is not allowed"],
                ["Assessment / attempt not found", "404", "Clear not-found message is returned"],
            ],
            [2.3 * inch, 0.7 * inch, 3.2 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 3.4: Exception handling scenarios in AssessIQ", s["caption"]))
    story.append(Paragraph("3.5.4 Benefit of This Approach", s["h3"]))
    story.append(
        Paragraph(
            "This style of exception handling keeps the backend code clean. Each service focuses on business "
            "rules, while the global handler formats the error response. Users receive understandable messages "
            "for common problems such as wrong password, pending teacher approval, or attempting a quiz again "
            "after submission.",
            s["body"],
        )
    )

    story.append(Paragraph("3.6 Collection Framework Usage", s["h2"]))
    story.append(Paragraph("Java collections are used throughout the backend:", s["body"]))
    story.append(
        bullets(
            [
                "<b>List:</b> stores assessments, questions and option sets returned by APIs",
                "<b>Set:</b> tracks already answered or already delivered question ids during an attempt",
                "<b>Map:</b> prepares analytics summaries and question-wise result review responses",
            ],
            s["bullet"],
        )
    )

    story.append(Paragraph("3.7 Database Connectivity", s["h2"]))
    story.append(
        Paragraph(
            "Spring Boot connects to MySQL using datasource properties. Credentials and JWT secret are taken "
            "from environment variables (DB_USERNAME, DB_PASSWORD, JWT_SECRET). JPA repositories provide CRUD "
            "methods, while Flyway applies versioned SQL migrations so that the schema stays consistent across runs.",
            s["body"],
        )
    )

    story.append(Paragraph("3.8 Important Code Snippets", s["h2"]))
    story.append(
        Paragraph(
            "This section presents the core backend snippets that implement security, adaptive "
            "delivery, scoring, result review and teacher approval in AssessIQ.",
            s["body"],
        )
    )

    story.extend(code_block(
        "3.8.1 JWT Token Generation",
        """
public String generateToken(User user) {
    Date now = new Date();
    return Jwts.builder()
            .subject(user.getId().toString())
            .claim("organizationId", user.getOrganization().getId())
            .claim("role", user.getRole().name())
            .issuedAt(now)
            .expiration(new Date(now.getTime() + EXPIRATION_TIME))
            .signWith(signingKey)
            .compact();
}
""",
        s,
    ))
    story.append(
        Paragraph(
            "After login, JwtService creates a signed JWT with user id, organization id and role.",
            s["body"],
        )
    )

    story.extend(code_block(
        "3.8.2 JWT Authentication Filter",
        """
String header = request.getHeader("Authorization");
if (header != null && header.startsWith("Bearer ")) {
    String token = header.substring(7);
    Claims claims = jwtService.validateToken(token);
    Long userId = Long.valueOf(claims.getSubject());
    User user = userRepository.findById(userId).orElse(null);
    if (user != null && Boolean.TRUE.equals(user.getActive())
            && user.getOrganization().getId().equals(
                claims.get("organizationId", Long.class))
            && user.getRole().name().equals(
                claims.get("role", String.class))) {
        var authorities = List.of(
            new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                user.getId(), null, authorities));
    }
}
""",
        s,
    ))
    story.append(
        Paragraph(
            "The filter validates Bearer tokens and sets Spring Security authentication for protected APIs.",
            s["body"],
        )
    )

    story.extend(code_block(
        "3.8.3 Adaptive Difficulty Calculation",
        """
public Question.Difficulty calculateNextDifficulty(
        Question.Difficulty currentDifficulty, boolean isCorrect) {
    if (currentDifficulty == null) return Question.Difficulty.MEDIUM;
    switch (currentDifficulty) {
        case EASY:
            return isCorrect ? Question.Difficulty.MEDIUM
                             : Question.Difficulty.EASY;
        case MEDIUM:
            return isCorrect ? Question.Difficulty.HARD
                             : Question.Difficulty.EASY;
        case HARD:
            return isCorrect ? Question.Difficulty.HARD
                             : Question.Difficulty.MEDIUM;
        default:
            return Question.Difficulty.MEDIUM;
    }
}
""",
        s,
    ))
    story.append(
        Paragraph(
            "Correct answers increase difficulty; wrong answers decrease it within EASY/MEDIUM/HARD.",
            s["body"],
        )
    )

    story.extend(code_block(
        "3.8.4 Adaptive Next-Question Selection",
        """
Set<Long> answeredQuestionIds = answers.stream()
        .map(a -> a.getQuestion().getId()).collect(Collectors.toSet());
Set<Long> deliveredQuestionIds = deliveries.stream()
        .map(d -> d.getQuestion().getId()).collect(Collectors.toSet());
List<Question> remainingQuestions = assessmentQuestions.stream()
        .map(AssessmentQuestion::getQuestion)
        .filter(q -> !answeredQuestionIds.contains(q.getId()))
        .filter(q -> !deliveredQuestionIds.contains(q.getId()))
        .collect(Collectors.toList());
Question.Difficulty targetDifficulty =
        adaptiveQuestionService.calculateNextDifficulty(
                previousQuestion.getDifficulty(), isCorrect);
Optional<Question> matchingQuestion = remainingQuestions.stream()
        .filter(q -> q.getDifficulty() == targetDifficulty).findFirst();
Question selectedQuestion = matchingQuestion
        .orElse(remainingQuestions.get(0));
""",
        s,
    ))
    story.append(
        Paragraph(
            "Already answered/delivered questions are excluded; a matching difficulty question is chosen next.",
            s["body"],
        )
    )

    story.extend(code_block(
        "3.8.5 Exam Submission and Automatic Scoring",
        """
int totalScore = 0;
for (AssessmentQuestion assessmentQuestion : questions) {
    Question question = assessmentQuestion.getQuestion();
    for (StudentAnswer answer : answers) {
        if (answer.getQuestion().getId().equals(question.getId())) {
            if (Boolean.TRUE.equals(
                    answer.getSelectedOption().getCorrect())) {
                totalScore += question.getMarks();
            }
            break;
        }
    }
}
attempt.setScore(totalScore);
attempt.setStatus(ExamAttempt.Status.SUBMITTED);
attempt.setSubmittedAt(LocalDateTime.now());
""",
        s,
    ))
    story.append(
        Paragraph(
            "On submit, correct options add question marks; the attempt is then marked SUBMITTED.",
            s["body"],
        )
    )

    story.extend(code_block(
        "3.8.6 Result Review with Correct and Wrong Answers",
        """
boolean isCorrect = selectedOption != null
        && Boolean.TRUE.equals(selectedOption.getCorrect());
String status;
if (answer == null) {
    status = "UNANSWERED"; unansweredCount++;
} else if (isCorrect) {
    status = "CORRECT"; correctCount++;
} else {
    status = "WRONG"; wrongCount++;
}
""",
        s,
    ))
    story.append(
        Paragraph(
            "Result review marks each question CORRECT, WRONG or UNANSWERED for student feedback.",
            s["body"],
        )
    )

    story.extend(code_block(
        "3.8.7 Admin Teacher Approval",
        """
teacher.setApprovalStatus(status);  // APPROVED or REJECTED
teacher.setActive(active);          // true if approved
userRepository.save(teacher);
response.put("message",
    status == User.ApprovalStatus.APPROVED
        ? "Teacher approved successfully"
        : "Teacher request rejected");
response.put("approvalStatus", teacher.getApprovalStatus().name());
""",
        s,
    ))
    story.append(
        Paragraph(
            "These snippets cover the complete assessment cycle: secure login, adaptive delivery, "
            "scoring, detailed review and admin-controlled teacher activation.",
            s["body"],
        )
    )
    story.append(PageBreak())

    # CHAPTER 4
    story.append(Paragraph("Chapter 4: Results and Screenshots", s["h1"]))
    story.append(Paragraph("4.1 Main Application Screen", s["h2"]))
    story.append(
        Paragraph(
            "The login page is the entry point of the application. The user enters organization ID, email and "
            "password. After successful authentication, admin users are redirected to /admin, teachers to "
            "/teacher and students to /student.",
            s["body"],
        )
    )
    story.extend(fig_box("Figure 4.1: Login page of AssessIQ", s, "Insert Login Page screenshot"))

    story.append(Paragraph("4.2 Functional Screenshots", s["h2"]))
    for title, caption in [
        ("Admin dashboard with teachers, students, assessments and pending approvals:",
         "Figure 4.2: Admin dashboard showing organization overview and pending teacher approvals"),
        ("Teacher question bank with search and difficulty filters:",
         "Figure 4.3: Teacher question bank with search and difficulty filters"),
        ("Create assessment and manage assessment pages:",
         "Figure 4.4: Create and manage assessment page"),
        ("Teacher analytics with summary cards and score charts:",
         "Figure 4.5: Teacher analytics with summary cards and score charts"),
        ("Student dashboard showing available quizzes and examination history:",
         "Figure 4.6: Student dashboard showing available quizzes and examination history"),
        ("Exam page with timer, difficulty badge and shuffled options:",
         "Figure 4.7: Exam page with timer, difficulty badge and shuffled options"),
        ("Result page with score summary and correct/wrong answer review:",
         "Figure 4.8: Result page with score summary and correct/wrong answer review"),
    ]:
        story.append(Paragraph(f"<b>{title}</b>", s["body"]))
        story.extend(fig_box(caption, s, "Insert screenshot here"))

    story.append(Paragraph("4.3 Input and Output Demonstrations", s["h2"]))
    story.append(
        make_table(
            ["Input / Action", "Output / Result"],
            [
                ["Teacher publishes assessment", "Assessment status becomes PUBLISHED and it becomes visible to students"],
                ["Student answers correctly", "System increases difficulty and delivers a harder undelivered question"],
                ["Student answers wrongly", "System decreases difficulty and delivers an easier undelivered question"],
                ["Student submits or timer ends", "Final score and detailed review are shown; retake is blocked"],
                ["Admin approves teacher", "Teacher account becomes APPROVED and login succeeds"],
            ],
            [2.5 * inch, 3.7 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 4.1: Input and output demonstrations", s["caption"]))

    story.append(Paragraph("4.4 Error Handling Demonstrations", s["h2"]))
    story.append(
        make_table(
            ["Error Condition", "Observed Behaviour"],
            [
                ["Invalid credentials", "Login fails with unauthorized message"],
                ["Unapproved teacher login", "Access denied until admin approval"],
                ["Unauthorized page access", "Role-protected route redirects/blocks user"],
                ["Duplicate question attachment", "Conflict response; question not attached again"],
                ["Retake after submission", "Start attempt rejected for already submitted assessment"],
            ],
            [2.5 * inch, 3.7 * inch],
            s,
        )
    )
    story.append(Paragraph("Table 4.2: Error handling demonstrations", s["caption"]))
    story.append(PageBreak())

    # CONCLUSION
    story.append(Paragraph("Conclusion", s["h1"]))
    story.append(
        Paragraph(
            "AssessIQ successfully implements a complete online assessment workflow for academic and training "
            "organizations. The platform brings together authentication, role-based access, question bank "
            "management, assessment publishing, adaptive examinations, automatic scoring and detailed result "
            "review in one practical system.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "Through separate dashboards for admin, teacher and student users, the project demonstrates how a "
            "full-stack web application can support the complete assessment cycle. Teachers can create MCQ "
            "questions, prepare assessments and publish them for students. Students can attempt adaptive exams "
            "where the next question difficulty depends on previous answers. After submission, the system "
            "calculates scores automatically and presents a clear review of correct and incorrect responses.",
            s["body"],
        )
    )
    story.append(
        Paragraph(
            "The admin module further strengthens the system by monitoring users, assessments and recent "
            "attempts, while also approving teacher registration requests. From a technical perspective, the "
            "project shows effective use of React for the frontend, Spring Boot for the backend, MySQL for "
            "persistent storage, JWT-based security and a layered backend design. Overall, AssessIQ meets the "
            "stated objectives and provides a usable foundation that can be extended in future work with "
            "features such as richer question types, improved analytics and additional proctoring support.",
            s["body"],
        )
    )
    story.append(PageBreak())

    # REFERENCES
    story.append(Paragraph("References", s["h1"]))
    story.append(
        numbered(
            [
                "Spring Boot Documentation. https://docs.spring.io/spring-boot/",
                "React Documentation. https://react.dev/",
                "MySQL Documentation. https://dev.mysql.com/doc/",
                "JSON Web Token Introduction. https://jwt.io/introduction",
                "Class notes and laboratory resources for UCS553: Enterprise Web Application",
            ],
            s["bullet"],
        )
    )

    doc = SimpleDocTemplate(
        str(OUT),
        pagesize=A4,
        leftMargin=inch,
        rightMargin=inch,
        topMargin=0.85 * inch,
        bottomMargin=0.85 * inch,
        title="AssessIQ Mini Project Report",
        author="Inder, Aakriti, Shruti",
    )
    doc.build(story, onFirstPage=add_page_number, onLaterPages=add_page_number)

    print(f"Wrote {OUT}")
    try:
        DESKTOP_OUT.write_bytes(OUT.read_bytes())
        print(f"Wrote {DESKTOP_OUT}")
    except OSError as exc:
        print(f"Desktop copy skipped: {exc}")


if __name__ == "__main__":
    build()
