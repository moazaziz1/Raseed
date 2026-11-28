package com.moazaziz.raseed.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import androidx.core.content.FileProvider;

import com.moazaziz.raseed.data.model.Customer;
import com.moazaziz.raseed.data.model.Sale;
import com.moazaziz.raseed.data.model.SaleType;
import com.moazaziz.raseed.data.model.Transaction;
import com.moazaziz.raseed.data.model.TransactionType;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PDFGenerator {

    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;

    private PDFGenerator() {}

    public interface OnPdfGeneratedCallback {
        void onSuccess(File pdfFile);
        void onError(String message);
    }

    // ======== فاتورة معاملة واحدة ========
    public static void generateInvoice(Context context, Customer customer,
                                       Transaction transaction,
                                       OnPdfGeneratedCallback callback) {
        try {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            drawInvoiceContent(canvas, customer, transaction);

            document.finishPage(page);

            File outputDir = new File(context.getCacheDir(), "invoices");
            if (!outputDir.exists()) outputDir.mkdirs();

            File outputFile = new File(outputDir,
                    transaction.getInvoiceNumber() + ".pdf");

            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                document.writeTo(out);
            }
            document.close();

            callback.onSuccess(outputFile);

        } catch (IOException e) {
            callback.onError("فشل إنشاء ملف PDF: " + e.getMessage());
        }
    }

    private static void drawInvoiceContent(Canvas canvas, Customer customer,
                                           Transaction transaction) {
        canvas.drawColor(Color.WHITE);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.parseColor("#F5C518"));
        titlePaint.setTextSize(28);
        titlePaint.setFakeBoldText(true);
        titlePaint.setAntiAlias(true);

        Paint labelPaint = new Paint();
        labelPaint.setColor(Color.parseColor("#5F6B68"));
        labelPaint.setTextSize(13);
        labelPaint.setAntiAlias(true);

        Paint valuePaint = new Paint();
        valuePaint.setColor(Color.parseColor("#1A1F1E"));
        valuePaint.setTextSize(16);
        valuePaint.setAntiAlias(true);

        Paint amountPaint = new Paint();
        boolean isDebt = transaction.getType() == TransactionType.DEBT;
        amountPaint.setColor(Color.parseColor(isDebt ? "#E53935" : "#2E7D32"));
        amountPaint.setTextSize(24);
        amountPaint.setFakeBoldText(true);
        amountPaint.setAntiAlias(true);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#E5E7EB"));
        linePaint.setStrokeWidth(1);

        int left = 48;
        int y = 70;

        canvas.drawText("BalanceX", left, y, titlePaint);
        y += 20;

        Paint invoiceNumberPaint = new Paint(labelPaint);
        invoiceNumberPaint.setTextSize(14);
        canvas.drawText(transaction.getInvoiceNumber(), left, y + 20,
                invoiceNumberPaint);
        y += 60;

        canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
        y += 40;

        canvas.drawText("العميل", left, y, labelPaint);
        canvas.drawText(customer.getName(), left, y + 22, valuePaint);
        y += 55;

        if (customer.hasPhoneNumber()) {
            canvas.drawText("الهاتف", left, y, labelPaint);
            canvas.drawText(customer.getPhone(), left, y + 22, valuePaint);
            y += 55;
        }

        canvas.drawText("التاريخ", left, y, labelPaint);
        canvas.drawText(DateUtils.formatFull(transaction.getDate()),
                left, y + 22, valuePaint);
        y += 55;

        if (transaction.getItemNameSnapshot() != null
                && !transaction.getItemNameSnapshot().isEmpty()) {
            canvas.drawText("الصنف", left, y, labelPaint);
            canvas.drawText(transaction.getItemNameSnapshot(),
                    left, y + 22, valuePaint);
            y += 55;
        }

        canvas.drawText("النوع", left, y, labelPaint);
        canvas.drawText(isDebt ? "دين" : "دفعة", left, y + 22, valuePaint);
        y += 55;

        canvas.drawText("المبلغ", left, y, labelPaint);
        canvas.drawText(
                (isDebt ? "+" : "-") + CurrencyFormatter.format(transaction.getAmount()),
                left, y + 28, amountPaint);
        y += 65;

        canvas.drawText("الرصيد بعد المعاملة", left, y, labelPaint);
        canvas.drawText(CurrencyFormatter.format(transaction.getBalanceAfter()),
                left, y + 22, valuePaint);
        y += 60;

        canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
        y += 40;

        String qrContent = QRGenerator.buildInvoiceQrContent(transaction);
        Bitmap qrBitmap = QRGenerator.generate(qrContent, 160);
        if (qrBitmap != null) {
            float qrLeft = (PAGE_WIDTH - 160) / 2f;
            canvas.drawBitmap(qrBitmap, qrLeft, y, null);
            y += 175;

            Paint qrHintPaint = new Paint(labelPaint);
            qrHintPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("امسح الرمز لعرض الفاتورة داخل التطبيق",
                    PAGE_WIDTH / 2f, y, qrHintPaint);
        }
    }

    // ======== كشف حساب عميل كامل ========
    public static void generateCustomerStatement(Context context,
                                                 Customer customer,
                                                 List<Transaction> transactions,
                                                 double currentBalance,
                                                 OnPdfGeneratedCallback callback) {
        try {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            canvas.drawColor(Color.WHITE);

            Paint titlePaint = new Paint();
            titlePaint.setColor(Color.parseColor("#F5C518"));
            titlePaint.setTextSize(26);
            titlePaint.setFakeBoldText(true);
            titlePaint.setAntiAlias(true);

            Paint headerPaint = new Paint();
            headerPaint.setColor(Color.parseColor("#1A1A2E"));
            headerPaint.setTextSize(13);
            headerPaint.setFakeBoldText(true);
            headerPaint.setAntiAlias(true);

            Paint labelPaint = new Paint();
            labelPaint.setColor(Color.parseColor("#5F6B68"));
            labelPaint.setTextSize(11);
            labelPaint.setAntiAlias(true);

            Paint valuePaint = new Paint();
            valuePaint.setColor(Color.parseColor("#1A1F1E"));
            valuePaint.setTextSize(12);
            valuePaint.setAntiAlias(true);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.parseColor("#E5E7EB"));
            linePaint.setStrokeWidth(1);

            int left = 40;
            int y = 50;

            canvas.drawText("BalanceX", left, y, titlePaint);
            y += 18;
            canvas.drawText("نقطة شحن عزيز", left, y, labelPaint);
            y += 10;
            canvas.drawText("كشف حساب عميل", left + 200, y - 10, labelPaint);
            y += 10;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 20;

            canvas.drawText("العميل: " + customer.getName(), left, y, headerPaint);
            y += 18;
            if (customer.hasPhoneNumber()) {
                canvas.drawText("الهاتف: " + customer.getPhone(), left, y, labelPaint);
                y += 16;
            }
            canvas.drawText("تاريخ الكشف: "
                            + DateUtils.formatDateOnly(System.currentTimeMillis()),
                    left, y, labelPaint);
            y += 16;

            Paint balancePaint = new Paint(headerPaint);
            balancePaint.setColor(currentBalance > 0
                    ? Color.parseColor("#E53935")
                    : currentBalance < 0
                    ? Color.parseColor("#2E7D32")
                    : Color.parseColor("#5F6B68"));

            String balanceText;
            if (currentBalance > 0) {
                balanceText = "الرصيد المستحق: "
                        + CurrencyFormatter.format(currentBalance) + " (دين)";
            } else if (currentBalance < 0) {
                balanceText = "الرصيد: "
                        + CurrencyFormatter.format(Math.abs(currentBalance))
                        + " (رصيد زائد)";
            } else {
                balanceText = "الرصيد: مسدد بالكامل";
            }

            canvas.drawText(balanceText, left, y, balancePaint);
            y += 12;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 16;

            canvas.drawText("التاريخ", left, y, headerPaint);
            canvas.drawText("الصنف", left + 100, y, headerPaint);
            canvas.drawText("النوع", left + 250, y, headerPaint);
            canvas.drawText("المبلغ", left + 340, y, headerPaint);
            canvas.drawText("الحالة", left + 450, y, headerPaint);
            y += 6;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 14;

            for (Transaction t : transactions) {
                if (y > PAGE_HEIGHT - 80) break;

                boolean isDebt = t.getType() == TransactionType.DEBT;

                Paint rowPaint = new Paint(valuePaint);
                rowPaint.setColor(isDebt
                        ? Color.parseColor("#E53935")
                        : Color.parseColor("#2E7D32"));

                String date = DateUtils.formatDateOnly(t.getDate());
                String itemName = (t.getItemNameSnapshot() != null
                        && !t.getItemNameSnapshot().isEmpty())
                        ? t.getItemNameSnapshot() : "-";
                String type = isDebt ? "دين" : "دفعة";
                String amount = (isDebt ? "+" : "-")
                        + CurrencyFormatter.format(t.getAmount());
                String status = isDebt
                        ? (t.isPaid() ? "مدفوع" : "غير مدفوع") : "مدفوع";

                canvas.drawText(date, left, y, labelPaint);
                canvas.drawText(itemName, left + 100, y, labelPaint);
                canvas.drawText(type, left + 250, y, rowPaint);
                canvas.drawText(amount, left + 340, y, rowPaint);

                Paint statusPaint = new Paint(labelPaint);
                statusPaint.setColor(t.isPaid()
                        ? Color.parseColor("#2E7D32")
                        : Color.parseColor("#E53935"));
                canvas.drawText(status, left + 450, y, statusPaint);

                y += 4;
                canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
                y += 14;
            }

            y += 10;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 16;
            canvas.drawText("إجمالي المعاملات: " + transactions.size(),
                    left, y, labelPaint);
            y += 14;
            canvas.drawText(balanceText, left, y, balancePaint);

            document.finishPage(page);

            File outputDir = new File(context.getCacheDir(), "statements");
            if (!outputDir.exists()) outputDir.mkdirs();

            String safeName = customer.getName()
                    .replaceAll("[^a-zA-Z0-9\u0600-\u06FF]", "_");
            File outputFile = new File(outputDir, "statement_" + safeName + ".pdf");

            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                document.writeTo(out);
            }
            document.close();

            callback.onSuccess(outputFile);

        } catch (IOException e) {
            callback.onError("فشل إنشاء كشف الحساب: " + e.getMessage());
        }
    }

    // ======== تقرير المبيعات ========
    public static void generateSalesReport(Context context,
                                           List<Sale> sales,
                                           long startDate,
                                           long endDate,
                                           OnPdfGeneratedCallback callback) {
        try {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            canvas.drawColor(Color.WHITE);

            Paint titlePaint = new Paint();
            titlePaint.setColor(Color.parseColor("#F5C518"));
            titlePaint.setTextSize(26);
            titlePaint.setFakeBoldText(true);
            titlePaint.setAntiAlias(true);

            Paint headerPaint = new Paint();
            headerPaint.setColor(Color.parseColor("#1A1A2E"));
            headerPaint.setTextSize(12);
            headerPaint.setFakeBoldText(true);
            headerPaint.setAntiAlias(true);

            Paint labelPaint = new Paint();
            labelPaint.setColor(Color.parseColor("#5F6B68"));
            labelPaint.setTextSize(10);
            labelPaint.setAntiAlias(true);

            Paint valuePaint = new Paint();
            valuePaint.setColor(Color.parseColor("#1A1F1E"));
            valuePaint.setTextSize(11);
            valuePaint.setAntiAlias(true);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.parseColor("#E5E7EB"));
            linePaint.setStrokeWidth(1);

            int left = 40;
            int y = 50;

            // الترويسة
            canvas.drawText("BalanceX", left, y, titlePaint);
            y += 18;
            canvas.drawText("نقطة شحن عزيز  —  تقرير المبيعات", left, y, labelPaint);
            y += 14;
            canvas.drawText("من: " + DateUtils.formatDateOnly(startDate)
                            + "   إلى: " + DateUtils.formatDateOnly(endDate),
                    left, y, labelPaint);
            y += 10;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 16;

            // حساب الإجماليات
            double totalAll = 0;
            double totalWholesale = 0;
            double totalRetail = 0;
            double totalCash = 0;
            double totalDebt = 0;
            int countWholesale = 0;
            int countRetail = 0;

            for (Sale s : sales) {
                totalAll += s.getTotalPrice();
                if (s.getSaleType() == SaleType.WHOLESALE) {
                    totalWholesale += s.getTotalPrice();
                    countWholesale++;
                } else {
                    totalRetail += s.getTotalPrice();
                    countRetail++;
                }
                if (s.getPaymentType() ==
                        com.moazaziz.raseed.data.model.SalePaymentType.CASH) {
                    totalCash += s.getTotalPrice();
                } else {
                    totalDebt += s.getTotalPrice();
                }
            }

            // ملخص
            Paint summaryPaint = new Paint(headerPaint);
            summaryPaint.setColor(Color.parseColor("#1A1A2E"));

            canvas.drawText("إجمالي المبيعات: "
                    + CurrencyFormatter.format(totalAll), left, y, summaryPaint);
            y += 16;
            canvas.drawText("جملة (" + countWholesale + "): "
                            + CurrencyFormatter.format(totalWholesale),
                    left, y, labelPaint);
            canvas.drawText("مفرق (" + countRetail + "): "
                            + CurrencyFormatter.format(totalRetail),
                    left + 200, y, labelPaint);
            y += 14;
            canvas.drawText("نقدي: " + CurrencyFormatter.format(totalCash),
                    left, y, labelPaint);
            canvas.drawText("دين: " + CurrencyFormatter.format(totalDebt),
                    left + 200, y, labelPaint);
            y += 10;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 14;

            // عناوين الجدول
            canvas.drawText("المنتج", left, y, headerPaint);
            canvas.drawText("الكمية", left + 140, y, headerPaint);
            canvas.drawText("السعر", left + 210, y, headerPaint);
            canvas.drawText("الإجمالي", left + 290, y, headerPaint);
            canvas.drawText("النوع", left + 380, y, headerPaint);
            canvas.drawText("الدفع", left + 450, y, headerPaint);
            y += 6;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 12;

            // صفوف المبيعات
            for (Sale s : sales) {
                if (y > PAGE_HEIGHT - 60) break;

                boolean isWholesale = s.getSaleType() == SaleType.WHOLESALE;
                boolean isCash = s.getPaymentType() ==
                        com.moazaziz.raseed.data.model.SalePaymentType.CASH;

                Paint rowPaint = new Paint(valuePaint);
                rowPaint.setColor(isWholesale
                        ? Color.parseColor("#2E7D32")
                        : Color.parseColor("#E53935"));

                String qty = formatNumber(s.getQuantity())
                        + " × " + CurrencyFormatter.format(s.getUnitPrice());

                canvas.drawText(s.getProductName(), left, y, valuePaint);
                canvas.drawText(qty, left + 140, y, labelPaint);
                canvas.drawText(CurrencyFormatter.format(s.getUnitPrice()),
                        left + 210, y, labelPaint);
                canvas.drawText(CurrencyFormatter.format(s.getTotalPrice()),
                        left + 290, y, rowPaint);
                canvas.drawText(isWholesale ? "جملة" : "مفرق",
                        left + 380, y, rowPaint);

                Paint payPaint = new Paint(labelPaint);
                payPaint.setColor(isCash
                        ? Color.parseColor("#2E7D32")
                        : Color.parseColor("#E53935"));
                canvas.drawText(isCash ? "نقدي" : "دين", left + 450, y, payPaint);

                if (s.getCustomerNameSnapshot() != null
                        && !s.getCustomerNameSnapshot().isEmpty()) {
                    y += 10;
                    canvas.drawText("← " + s.getCustomerNameSnapshot(),
                            left + 140, y, labelPaint);
                }

                y += 4;
                canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
                y += 12;
            }

            // الملخص النهائي
            y += 8;
            canvas.drawLine(left, y, PAGE_WIDTH - left, y, linePaint);
            y += 14;
            canvas.drawText("إجمالي " + sales.size() + " عملية بيع: "
                            + CurrencyFormatter.format(totalAll),
                    left, y, summaryPaint);

            document.finishPage(page);

            File outputDir = new File(context.getCacheDir(), "reports");
            if (!outputDir.exists()) outputDir.mkdirs();

            String fileName = "sales_report_"
                    + DateUtils.formatDateOnly(startDate).replace("/", "-")
                    + ".pdf";
            File outputFile = new File(outputDir, fileName);

            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                document.writeTo(out);
            }
            document.close();

            callback.onSuccess(outputFile);

        } catch (IOException e) {
            callback.onError("فشل إنشاء تقرير المبيعات: " + e.getMessage());
        }
    }

    // ══════════ كشف حساب لكل العملاء مجتمعين ══════════
    public static void generateAllCustomersStatement(
            Context context,
            List<com.moazaziz.raseed.data.model.CustomerWithBalance> customers,
            OnPdfGeneratedCallback callback) {

        try {
            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(595, 842, 1)
                            .create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint titlePaint = new Paint();
            titlePaint.setTextSize(20f);
            titlePaint.setFakeBoldText(true);
            titlePaint.setColor(Color.parseColor("#2D1B4E"));
            titlePaint.setTextAlign(Paint.Align.RIGHT);

            Paint subPaint = new Paint();
            subPaint.setTextSize(11f);
            subPaint.setColor(Color.parseColor("#6B7099"));
            subPaint.setTextAlign(Paint.Align.RIGHT);

            Paint headerPaint = new Paint();
            headerPaint.setTextSize(11f);
            headerPaint.setFakeBoldText(true);
            headerPaint.setColor(Color.WHITE);
            headerPaint.setTextAlign(Paint.Align.RIGHT);

            Paint headerBgPaint = new Paint();
            headerBgPaint.setColor(Color.parseColor("#2D1B4E"));

            Paint rowPaint = new Paint();
            rowPaint.setTextSize(11f);
            rowPaint.setColor(Color.parseColor("#0F1330"));
            rowPaint.setTextAlign(Paint.Align.RIGHT);

            Paint debtPaint = new Paint();
            debtPaint.setTextSize(11f);
            debtPaint.setFakeBoldText(true);
            debtPaint.setColor(Color.parseColor("#FF5470"));
            debtPaint.setTextAlign(Paint.Align.RIGHT);

            Paint paymentPaint = new Paint();
            paymentPaint.setTextSize(11f);
            paymentPaint.setFakeBoldText(true);
            paymentPaint.setColor(Color.parseColor("#00D9A3"));
            paymentPaint.setTextAlign(Paint.Align.RIGHT);

            Paint linePaint = new Paint();
            linePaint.setColor(Color.parseColor("#E4E7F2"));
            linePaint.setStrokeWidth(1f);

            int rightMargin = 560;
            int y = 50;

            canvas.drawText("كشف حساب جميع العملاء", rightMargin, y, titlePaint);
            y += 22;

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                    "dd/MM/yyyy - HH:mm", java.util.Locale.getDefault());
            canvas.drawText("تاريخ التقرير: " + sdf.format(new java.util.Date()),
                    rightMargin, y, subPaint);
            y += 18;
            canvas.drawText("عدد العملاء: " + customers.size(),
                    rightMargin, y, subPaint);
            y += 30;

            canvas.drawRect(35, y - 16, 560, y + 6, headerBgPaint);
            canvas.drawText("اسم العميل", rightMargin, y, headerPaint);
            canvas.drawText("الحالة", 380, y, headerPaint);
            canvas.drawText("المبلغ", 200, y, headerPaint);
            y += 26;

            double totalDebt = 0;
            double totalCredit = 0;
            int settledCount = 0;

            for (com.moazaziz.raseed.data.model.CustomerWithBalance cwb : customers) {
                if (y > 780) {
                    document.finishPage(page);
                    page = document.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 50;

                    canvas.drawRect(35, y - 16, 560, y + 6, headerBgPaint);
                    canvas.drawText("اسم العميل", rightMargin, y, headerPaint);
                    canvas.drawText("الحالة", 380, y, headerPaint);
                    canvas.drawText("المبلغ", 200, y, headerPaint);
                    y += 26;
                }

                double balance = cwb.getBalance();
                String name = cwb.getCustomer().getName();

                canvas.drawText(name, rightMargin, y, rowPaint);

                if (balance > 0) {
                    canvas.drawText("عليه دين", 380, y, debtPaint);
                    canvas.drawText(
                            CurrencyFormatter.format(balance), 200, y, debtPaint);
                    totalDebt += balance;
                } else if (balance < 0) {
                    canvas.drawText("له رصيد", 380, y, paymentPaint);
                    canvas.drawText(
                            CurrencyFormatter.format(Math.abs(balance)),
                            200, y, paymentPaint);
                    totalCredit += Math.abs(balance);
                } else {
                    canvas.drawText("مسدد", 380, y, subPaint);
                    canvas.drawText("0.00", 200, y, subPaint);
                    settledCount++;
                }

                y += 22;
                canvas.drawLine(35, y - 14, 560, y - 14, linePaint);
            }

            y += 20;
            canvas.drawLine(35, y - 14, 560, y - 14, linePaint);
            y += 10;

            canvas.drawText(
                    "إجمالي الديون: " + CurrencyFormatter.format(totalDebt),
                    rightMargin, y, debtPaint);
            y += 20;
            canvas.drawText(
                    "إجمالي الأرصدة: " + CurrencyFormatter.format(totalCredit),
                    rightMargin, y, paymentPaint);
            y += 20;
            canvas.drawText(
                    "عملاء مسددون: " + settledCount,
                    rightMargin, y, subPaint);

            document.finishPage(page);

            File dir = new File(context.getExternalFilesDir(null), "statements");
            if (!dir.exists()) dir.mkdirs();

            String fileName = "all_customers_statement_"
                    + System.currentTimeMillis() + ".pdf";
            File file = new File(dir, fileName);

            FileOutputStream out = new FileOutputStream(file);
            document.writeTo(out);
            document.close();
            out.close();

            if (callback != null) callback.onSuccess(file);

        } catch (Exception e) {
            if (callback != null) {
                callback.onError(e.getMessage() != null
                        ? e.getMessage() : "فشل توليد التقرير");
            }
        }
    }

    private static String formatNumber(double number) {
        if (number == Math.floor(number)) {
            return String.valueOf((int) number);
        }
        return String.valueOf(number);
    }

    public static android.net.Uri getShareableUri(Context context, File pdfFile) {
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                pdfFile
        );
    }
}
