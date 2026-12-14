package com.hms.chatbot;

import com.hms.i18n.Messages;
import com.hms.model.Appointment;
import com.hms.model.Billing;
import com.hms.model.Department;
import com.hms.model.Doctor;
import com.hms.model.LabRequest;
import com.hms.model.Patient;
import com.hms.model.Prescription;
import com.hms.model.User;
import com.hms.service.AppointmentService;
import com.hms.service.BillingService;
import com.hms.service.DepartmentService;
import com.hms.service.LabRequestService;
import com.hms.service.PrescriptionService;
import com.hms.service.UserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The Hospital Assistant: a local, rule-based question answerer.
 * <p>
 * It is deliberately NOT a medical system. It explains how to use the hospital
 * software and reads the signed-in user's own records to answer questions such
 * as "what are my appointments?". Anything that looks like a request for
 * clinical advice is refused and redirected to a doctor - see
 * {@link #MEDICAL_WORDS} and the check at the top of {@link #answer(String)}.
 * <p>
 * No network access, no API key and no third-party library is involved: intents
 * are matched by keyword against a table held in this class, in all three
 * supported languages.
 */
public class ChatbotEngine {

    /** One rule: an intent name plus the words that trigger it. */
    private static final class Rule {
        final String intent;
        final List<String> keywords;
        Rule(String intent, String... keywords) {
            this.intent = intent;
            this.keywords = Arrays.asList(keywords);
        }
    }

    /**
     * Words that indicate a request for clinical advice rather than help with
     * the software. Matching any of these produces the refusal message.
     */
    private static final List<String> MEDICAL_WORDS = Arrays.asList(
            "diagnose", "diagnosis", "what is wrong with me", "do i have",
            "symptom", "symptoms", "treat me", "cure", "medicine for",
            "should i take", "is it serious", "why do i feel",
            "诊断", "我得了", "症状", "怎么治", "吃什么药", "严重吗",
            "diagnosis saya", "gejala", "ubat apa", "adakah saya",
            "rawat saya", "teruk tak");

    /**
     * The intent table. Keywords are matched case-insensitively as substrings,
     * so "Where are my lab results?" and "lab result" both hit LAB_RESULTS.
     * Order matters: the first rule with the most keyword hits wins.
     */
    private static final List<Rule> RULES = Arrays.asList(
            new Rule("MY_APPOINTMENTS",
                    "my appointment", "my appointments", "appointments today",
                    "do i have an appointment", "when is my appointment",
                    "我的预约", "我有预约", "今天的预约", "什么时候看病",
                    "temujanji saya", "bila temujanji"),
            new Rule("BOOK",
                    "book", "booking", "make an appointment", "new appointment",
                    "schedule an appointment", "预约", "挂号", "怎么预约",
                    "tempah", "menempah", "buat temujanji"),
            new Rule("VIEW_APPOINTMENTS",
                    "see my appointments", "view appointments", "where are my appointments",
                    "appointment list", "查看预约", "预约在哪", "lihat temujanji",
                    "senarai temujanji"),
            new Rule("LAB_RESULTS",
                    "lab result", "lab results", "test result", "blood test",
                    "imaging", "x-ray", "xray", "scan result", "radiology",
                    "化验", "检验结果", "报告", "影像", "x光", "拍片",
                    "keputusan makmal", "ujian darah", "pengimejan", "x-ray saya"),
            new Rule("PRESCRIPTION",
                    "prescription", "medication", "my medicine", "drugs", "pills",
                    "处方", "药", "开药", "用药",
                    "preskripsi", "ubat saya", "senarai ubat"),
            new Rule("BILLING",
                    "bill", "bills", "billing", "pay", "payment", "invoice",
                    "how much do i owe", "outstanding",
                    "账单", "缴费", "付款", "多少钱", "欠费",
                    "bil", "bayar", "pembayaran", "invois", "berapa"),
            new Rule("CHECKIN",
                    "check in", "check-in", "checkin", "qr", "arrive", "arrived",
                    "签到", "报到", "二维码",
                    "daftar masuk", "kod qr"),
            new Rule("DEPARTMENTS",
                    "department", "departments", "specialty", "specialties",
                    "which clinics", "科室", "部门", "专科",
                    "jabatan", "kepakaran", "klinik apa"),
            new Rule("HISTORY",
                    "medical history", "my records", "past visits", "previous visit",
                    "病历", "就诊记录", "历史",
                    "sejarah perubatan", "rekod saya", "lawatan lepas"),
            new Rule("SERVICES",
                    "services", "what do you offer", "facilities", "what services",
                    "服务", "提供什么", "设施",
                    "perkhidmatan", "kemudahan", "apa yang ditawarkan"),
            new Rule("EMERGENCY",
                    "emergency", "urgent", "999", "ambulance", "accident",
                    "急诊", "紧急", "救护车", "事故",
                    "kecemasan", "ambulans", "segera"),
            new Rule("WAITING",
                    "waiting list", "fully booked", "no slots", "queue",
                    "候补", "排队", "约满",
                    "senarai menunggu", "penuh", "giliran"),
            new Rule("CANCEL",
                    "cancel", "reschedule", "change my appointment", "postpone",
                    "取消", "改期", "更改预约",
                    "batal", "tukar temujanji", "tunda"),
            new Rule("PROFILE",
                    "profile", "my details", "change my phone", "update my email",
                    "资料", "个人信息", "改电话",
                    "profil", "butiran saya", "tukar telefon"),
            new Rule("LANGUAGE",
                    "language", "chinese", "malay", "english", "translate",
                    "语言", "中文", "英文", "马来文",
                    "bahasa", "terjemah", "tukar bahasa"),
            new Rule("HOURS",
                    "opening hours", "what time", "when do you open", "closing",
                    "营业时间", "几点", "开门",
                    "waktu operasi", "pukul berapa", "waktu buka"),
            new Rule("GREETING",
                    "hello", "hi ", "hey", "good morning", "good afternoon",
                    "你好", "您好", "早上好",
                    "helo", "hai", "selamat pagi", "apa khabar")
    );

    private final User user;
    private final AppointmentService appointmentService = new AppointmentService();
    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final BillingService billingService = new BillingService();
    private final LabRequestService labRequestService = new LabRequestService();
    private final DepartmentService departmentService = new DepartmentService();
    private final UserService userService = new UserService();

    public ChatbotEngine(User user) {
        this.user = user;
    }

    /** The line shown when the assistant is first opened. */
    public String greeting() {
        String name = user == null ? "" : firstWord(user.getFullName());
        return Messages.t("chat.greeting", name);
    }

    /** Question prompts offered to the user, tailored to their role. */
    public List<String> suggestions() {
        List<String> out = new ArrayList<>();
        if (user instanceof Patient) {
            out.add(Messages.t("chat.s.myAppointments"));
            out.add(Messages.t("chat.s.labResults"));
            out.add(Messages.t("chat.s.billing"));
            out.add(Messages.t("chat.s.book"));
        } else if (user instanceof Doctor) {
            out.add(Messages.t("chat.s.todayAppointments"));
            out.add(Messages.t("chat.s.labResults"));
            out.add(Messages.t("chat.s.departments"));
        } else {
            out.add(Messages.t("chat.s.departments"));
            out.add(Messages.t("chat.s.services"));
            out.add(Messages.t("chat.s.hours"));
        }
        return out;
    }

    /**
     * Answers one question.
     *
     * @param question free text typed by the user, in any supported language
     * @return the reply, never {@code null} and never empty
     */
    public String answer(String question) {
        if (question == null || question.trim().isEmpty()) {
            return Messages.t("chat.unknown");
        }
        String q = question.toLowerCase(Locale.ROOT).trim();

        // Safety first: never attempt anything that resembles clinical advice.
        for (String w : MEDICAL_WORDS) {
            if (q.contains(w)) return Messages.t("chat.medical");
        }

        String intent = bestIntent(q);
        if (intent == null) return Messages.t("chat.unknown");

        switch (intent) {
            case "MY_APPOINTMENTS":     return myAppointments();
            case "BOOK":                return Messages.t("chat.a.book");
            case "VIEW_APPOINTMENTS":   return Messages.t("chat.a.viewAppointments");
            case "LAB_RESULTS":         return labResults();
            case "PRESCRIPTION":        return prescriptions();
            case "BILLING":             return billing();
            case "CHECKIN":             return Messages.t("chat.a.checkin");
            case "DEPARTMENTS":         return departments();
            case "HISTORY":             return Messages.t("chat.a.history");
            case "SERVICES":            return Messages.t("chat.a.services");
            case "EMERGENCY":           return Messages.t("chat.a.emergency");
            case "WAITING":             return Messages.t("chat.a.waiting");
            case "CANCEL":              return Messages.t("chat.a.cancel");
            case "PROFILE":             return Messages.t("chat.a.profile");
            case "LANGUAGE":            return Messages.t("chat.a.language");
            case "HOURS":               return Messages.t("chat.a.hours");
            case "GREETING":            return greeting();
            default:                    return Messages.t("chat.unknown");
        }
    }

    /** @return the intent with the most keyword hits, or {@code null} for none. */
    private String bestIntent(String q) {
        String best = null;
        int bestScore = 0;
        for (Rule r : RULES) {
            int score = 0;
            for (String kw : r.keywords) {
                if (q.contains(kw)) score += kw.length();  // longer match = stronger
            }
            if (score > bestScore) { bestScore = score; best = r.intent; }
        }
        return best;
    }

    // ---------------- data-backed answers ----------------

    /**
     * Reads the signed-in user's real bookings. A doctor is told about today;
     * a patient about everything still upcoming.
     */
    private String myAppointments() {
        if (user instanceof Doctor) {
            String today = LocalDate.now().toString();
            List<Appointment> list = appointmentService.getByDoctorAndDate(user.getUserId(), today);
            if (list.isEmpty()) return Messages.t("chat.a.doctorToday.none");
            StringBuilder sb = new StringBuilder(Messages.t("chat.a.doctorToday", list.size()));
            for (Appointment a : list) {
                sb.append('\n').append("  • ").append(a.getTime()).append("  ")
                  .append(nameOf(a.getPatientId())).append("  (")
                  .append(a.getStatus().getLabel()).append(')');
            }
            return sb.toString();
        }
        if (user instanceof Patient) {
            List<Appointment> upcoming = new ArrayList<>();
            String today = LocalDate.now().toString();
            for (Appointment a : appointmentService.getByPatient(user.getUserId())) {
                if (a.getStatus().isActive() && a.getDate().compareTo(today) >= 0) upcoming.add(a);
            }
            if (upcoming.isEmpty()) return Messages.t("chat.a.myAppointments.none");
            StringBuilder sb = new StringBuilder(Messages.t("chat.a.myAppointments", upcoming.size()));
            for (Appointment a : upcoming) {
                sb.append('\n').append("  • ").append(a.getDate()).append("  ")
                  .append(a.getTime()).append("  ").append(nameOf(a.getDoctorId()))
                  .append("  (").append(a.getStatus().getLabel()).append(')');
            }
            return sb.toString();
        }
        return Messages.t("chat.a.viewAppointments");
    }

    private String labResults() {
        if (!(user instanceof Patient)) return Messages.t("chat.a.labResults");
        int done = 0;
        for (LabRequest r : labRequestService.getByPatient(user.getUserId())) {
            if (r.getStatus() == LabRequest.Status.COMPLETED) done++;
        }
        if (done == 0) return Messages.t("chat.a.myResults.none") + "\n"
                + Messages.t("chat.a.labResults");
        return Messages.t("chat.a.myResults", done) + "\n" + Messages.t("chat.a.labResults");
    }

    private String prescriptions() {
        if (!(user instanceof Patient)) return Messages.t("chat.a.prescription");
        List<Prescription> list = prescriptionService.getByPatient(user.getUserId());
        if (list.isEmpty()) return Messages.t("chat.a.myPrescriptions.none");
        Prescription latest = list.get(list.size() - 1);
        String desc = latest.getMedication() + " " + latest.getDosage();
        return Messages.t("chat.a.myPrescriptions", list.size(), desc.trim())
                + "\n" + Messages.t("chat.a.prescription");
    }

    private String billing() {
        if (!(user instanceof Patient)) return Messages.t("chat.a.billing");
        int unpaid = 0;
        double total = 0;
        for (Billing b : billingService.getByPatient(user.getUserId())) {
            if (b.getStatus() != Billing.Status.PAID) {
                unpaid++;
                total += b.getFinalAmount();
            }
        }
        if (unpaid == 0) return Messages.t("chat.a.myBills.none") + "\n"
                + Messages.t("chat.a.billing");
        return Messages.t("chat.a.myBills", unpaid, String.format(Locale.ROOT, "%.2f", total))
                + "\n" + Messages.t("chat.a.billing");
    }

    private String departments() {
        List<Department> all = departmentService.getAll();
        if (all.isEmpty()) return Messages.t("common.none.found");
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < all.size(); i++) {
            if (i > 0) names.append(", ");
            names.append(all.get(i).getName());
        }
        return Messages.t("chat.a.departments", names.toString());
    }

    /** Resolves a user id to a display name, falling back to the id itself. */
    private String nameOf(String userId) {
        User u = userService.findById(userId);
        return u == null ? userId : u.getFullName();
    }

    private static String firstWord(String s) {
        if (s == null || s.trim().isEmpty()) return "";
        String[] parts = s.trim().split("\\s+");
        return parts[parts.length - 1];
    }
}
