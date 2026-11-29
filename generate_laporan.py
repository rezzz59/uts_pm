import os
from PIL import Image, ImageDraw, ImageFont
from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import cm
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, Image as RLImage, PageBreak
)

STUDENT_NAME = "Ahmad Rifa'i"
STUDENT_NIM = "240104040053"
STUDENT_CLASS = "TI24A"
APP_ID = "id.ac.uinantasari.kampuscare.ahmad"
ACCENT_HEX = "#0F766E"
PDF_NAME = "Laporan-UTS-KampusCare-AhmadRifai.pdf"


def draw_wireframe_sketches(out_path: str):
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    w, h = 1500, 620
    img = Image.new("RGB", (w, h), "#F8FAFC")
    draw = ImageDraw.Draw(img)
    font = ImageFont.load_default()

    screens = [
        ("1. Beranda", [
            ("TopBar: KampusCare", 20, 48, "#0F766E", "#FFFFFF"),
            ("Card: Nama & Deskripsi", 60, 125, "#CCFBF1", "#0F172A"),
            ("Card: Total Catatan (N)", 135, 195, "#FFFFFF", "#0F172A"),
            ("[+] Tambah Catatan", 215, 255, "#0F766E", "#FFFFFF"),
            ("Lihat Daftar Catatan", 265, 305, "#E2E8F0", "#0F172A"),
            ("BottomNav: Beranda|Daftar|Set", 465, 505, "#FFFFFF", "#0F172A"),
        ]),
        ("2. Daftar Catatan", [
            ("TopBar: Daftar Catatan", 20, 48, "#0F766E", "#FFFFFF"),
            ("Urutan: Terbaru | N data", 54, 78, "#E2E8F0", "#0F172A"),
            ("Item 1: Judul, Kat, Lok", 90, 155, "#FFFFFF", "#0F172A"),
            ("Item 2: Judul, Kat, Lok", 165, 230, "#FFFFFF", "#0F172A"),
            ("Item 3 / Empty State", 240, 305, "#FFFFFF", "#0F172A"),
            ("FAB [+] (Kanan Bawah)", 405, 445, "#0F766E", "#FFFFFF"),
            ("BottomNav: Beranda|Daftar|Set", 465, 505, "#FFFFFF", "#0F172A"),
        ]),
        ("3. Rincian Catatan", [
            ("TopBar: <- Rincian", 20, 48, "#0F766E", "#FFFFFF"),
            ("Badge: Tersimpan di perangkat", 60, 88, "#DCFCE7", "#15803D"),
            ("Judul Temuan", 98, 130, "#F8FAFC", "#0F172A"),
            ("Card: Kategori, Lokasi,\nWaktu, ID, Deskripsi", 140, 310, "#FFFFFF", "#0F172A"),
            ("[Ubah]       [Hapus]", 330, 375, "#0F766E", "#FFFFFF"),
            ("(Hapus -> Dialog Konfirmasi)", 390, 420, "#FEE2E2", "#B91C1C"),
        ]),
        ("4. Form Tambah/Ubah", [
            ("TopBar: <- Tambah/Ubah", 20, 48, "#0F766E", "#FFFFFF"),
            ("Input: Judul (5-100) *", 65, 115, "#FFFFFF", "#0F172A"),
            ("Dropdown: Kategori *", 130, 180, "#FFFFFF", "#0F172A"),
            ("Input: Lokasi (3-80) *", 195, 245, "#FFFFFF", "#0F172A"),
            ("Input: Deskripsi (20-500)*", 260, 355, "#FFFFFF", "#0F172A"),
            ("[Simpan ke Perangkat]", 375, 420, "#0F766E", "#FFFFFF"),
        ]),
        ("5. Pengaturan", [
            ("TopBar: Pengaturan", 20, 48, "#0F766E", "#FFFFFF"),
            ("Card Urutan (SharedPrefs):\n(o) Terbaru\n( ) Terlama", 65, 175, "#FFFFFF", "#0F172A"),
            ("Card Identitas Pengembang:\nNama, NIM, Kelas", 195, 310, "#FFFFFF", "#0F172A"),
            ("Uji ID Tidak Ditemukan (U15)", 330, 370, "#E2E8F0", "#0F172A"),
            ("BottomNav: Beranda|Daftar|Set", 465, 505, "#FFFFFF", "#0F172A"),
        ]),
    ]

    pad_x = 25
    card_w = 270
    gap = 25
    top_y = 45

    draw.text((25, 14), f"Sketsa Wireframe 5 Layar Utama - KampusCare ({STUDENT_NAME})", fill="#0F172A", font=font)

    for idx, (title, boxes) in enumerate(screens):
        x0 = pad_x + idx * (card_w + gap)
        x1 = x0 + card_w
        y0 = top_y
        y1 = top_y + 530

        draw.rectangle([x0, y0, x1, y1], fill="#FFFFFF", outline="#64748B", width=2)
        draw.text((x0 + 8, y0 + 6), title, fill="#0F172A", font=font)

        for label, by0, by1, bg, fg in boxes:
            draw.rectangle([x0 + 12, y0 + by0, x1 - 12, y0 + by1], fill=bg, outline="#94A3B8", width=1)
            draw.multiline_text((x0 + 18, y0 + by0 + 8), label, fill=fg, font=font)

    img.save(out_path)


def build_pdf():
    sketch_path = os.path.join("docs", "sketsa_5_layar.png")
    draw_wireframe_sketches(sketch_path)

    doc = SimpleDocTemplate(
        PDF_NAME,
        pagesize=A4,
        leftMargin=1.8 * cm,
        rightMargin=1.8 * cm,
        topMargin=1.8 * cm,
        bottomMargin=1.8 * cm,
    )
    styles = getSampleStyleSheet()
    accent = colors.HexColor(ACCENT_HEX)

    h1 = ParagraphStyle("H1", parent=styles["Heading1"], textColor=accent, spaceAfter=8)
    h2 = ParagraphStyle("H2", parent=styles["Heading2"], textColor=accent, spaceBefore=12, spaceAfter=6)
    body = ParagraphStyle("Body", parent=styles["BodyText"], fontSize=10, leading=14, spaceAfter=6)
    small = ParagraphStyle("Small", parent=styles["BodyText"], fontSize=8.5, leading=11)

    story = []
    story.append(Paragraph("Laporan Singkat Proyek UTS — Pemrograman Mobile", h1))
    story.append(Paragraph("<b>Studi Kasus: KampusCare — Aplikasi Catatan Fasilitas Kampus</b>", body))
    story.append(Spacer(1, 6))

    ident_data = [
        ["Nama Mahasiswa", STUDENT_NAME],
        ["NIM", STUDENT_NIM],
        ["Kelas", STUDENT_CLASS],
        ["Dosen Pengampu", "Muhayat, M.IT"],
        ["Application ID", APP_ID],
        ["Stack Teknologi", "Kotlin, XML Views, ViewBinding, Material3, Room, SharedPreferences, MVVM"],
    ]
    t_ident = Table(ident_data, colWidths=[4.5 * cm, 12.5 * cm])
    t_ident.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (0, -1), colors.HexColor("#F1F5F9")),
        ("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#CBD5E1")),
        ("FONTNAME", (0, 0), (0, -1), "Helvetica-Bold"),
        ("FONTSIZE", (0, 0), (-1, -1), 9.5),
        ("PADDING", (0, 0), (-1, -1), 6),
    ]))
    story.append(t_ident)
    story.append(Spacer(1, 10))

    # 1. Sketsa & Keputusan Desain
    story.append(Paragraph("1. Sketsa Lima Layar & Tiga Keputusan Desain", h2))
    story.append(RLImage(sketch_path, width=17.0 * cm, height=7.0 * cm))
    story.append(Spacer(1, 6))
    story.append(Paragraph("<b>Tiga Keputusan Desain Utama:</b>", body))
    story.append(Paragraph(
        "1. <b>Posisi Tombol Tambah:</b> Ditempatkan sebagai tombol utama di Beranda, FAB di pojok kanan bawah Daftar Catatan, dan tombol aksi pada kondisi kosong agar pengguna selalu memiliki akses 1 ketukan.<br/>"
        "2. <b>Label Simpan ke Perangkat:</b> Menegaskan bahwa aplikasi bekerja secara lokal (offline-first) menggunakan SQLite/Room tanpa ketergantungan internet.<br/>"
        "3. <b>Pembedaan Aksi Hapus:</b> Tombol Ubah memakai gaya Filled Button primer, sedangkan tombol Hapus memakai Outlined Button merah disertai ikon tempat sampah dan wajib melalui dialog konfirmasi.",
        body
    ))

    # 2. Arsitektur & Skema Room
    story.append(Paragraph("2. Arsitektur Aplikasi & Skema Room", h2))
    story.append(Paragraph(
        "Aplikasi memisahkan tanggung jawab menjadi lapisan Data (<b>FacilityNoteEntity</b>, <b>FacilityNoteDao</b>, <b>KampusCareDatabase</b>, <b>SortPreferences</b>, <b>FacilityNoteRepository</b>), "
        "lapisan ViewModel (<b>MainViewModel</b> dan <b>FormViewModel</b> dengan <b>SavedStateHandle</b>), serta lapisan UI (<b>MainActivity</b> dengan 4 Fragment dan <b>FormActivity</b> via explicit Intent). "
        "Binding Fragment dilepas pada <i>onDestroyView()</i>.",
        body
    ))

    # 3. Hasil Pengujian
    story.append(Paragraph("3. Ringkasan Pengujian (Unit Test & Skenario U01–U15)", h2))
    story.append(Paragraph(
        "<b>Unit Test Otomatis (./gradlew test):</b> 4/4 skenario LULUS (validasi input tidak valid, persistensi ID & waktuDibuat saat update, penanganan ID tidak ditemukan, serta pengurutan Terbaru/Terlama).",
        body
    ))

    u_rows = [
        ["ID", "Skenario Uji", "Status", "Bukti / Catatan"],
        ["U01", "Membuka aplikasi tanpa catatan", "Siap Uji Perangkat", "Beranda tampil 0 catatan; Daftar tampil empty state"],
        ["U02", "Menyimpan formulir kosong / tidak valid", "Lulus (Unit) / Siap Uji HP", "Pesan error per kolom tampil; input tidak dikosongkan"],
        ["U03", "Menambah catatan valid", "Lulus (Unit) / Siap Uji HP", "Catatan tersimpan dengan ID otomatis & waktuDibuat"],
        ["U04", "Menambah lima catatan (>=3 kategori)", "Siap Uji Perangkat", "Jumlah di Beranda & Daftar sesuai isi database"],
        ["U05", "Memilih item daftar", "Siap Uji Perangkat", "Rincian menampilkan catatan sesuai ID item"],
        ["U06", "Mengubah catatan", "Lulus (Unit) / Siap Uji HP", "Data berubah; ID & waktuDibuat tetap; jumlah tetap"],
        ["U07", "Membatalkan penghapusan", "Siap Uji Perangkat", "Dialog konfirmasi -> Batal mempertahankan data"],
        ["U08", "Mengonfirmasi penghapusan", "Lulus (Unit) / Siap Uji HP", "Catatan hilang dari database dan daftar"],
        ["U09", "Mengganti urutan daftar", "Lulus (Unit) / Siap Uji HP", "Urutan sesuai pilihan dan tersimpan di SharedPreferences"],
        ["U10", "Force stop lalu buka ulang", "Siap Uji Perangkat", "Data Room & preferensi urutan tetap bertahan"],
        ["U11", "Rotasi saat mengisi atau menyunting", "Siap Uji Perangkat", "FormViewModel + SavedStateHandle menjaga input"],
        ["U12", "Navigasi dan tombol Back", "Siap Uji Perangkat", "Back kembali ke layar sebelumnya tanpa tumpukan keliru"],
        ["U13", "Layar sempit, landscape, font besar, keyboard", "Siap Uji Perangkat", "NestedScrollView + adjustResize + target sentuh >=48dp"],
        ["U14", "Mode pesawat & ketukan simpan berulang", "Siap Uji Perangkat", "Offline-first; isSubmitting cegah record ganda"],
        ["U15", "Membuka ID tidak ditemukan", "Lulus (Unit) / Siap Uji HP", "Pesan aman tampil; tidak crash; tombol uji di Pengaturan"],
    ]
    t_u = Table(
        [[Paragraph(c, small) for c in row] for row in u_rows],
        colWidths=[1.3 * cm, 5.5 * cm, 3.7 * cm, 6.5 * cm],
        repeatRows=1
    )
    t_u.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), accent),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#CBD5E1")),
        ("PADDING", (0, 0), (-1, -1), 4),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
    ]))
    story.append(t_u)
    story.append(PageBreak())

    # 4. Jawaban 7 Pertanyaan Analitis
    story.append(Paragraph("4. Jawaban 7 Pertanyaan Analitis", h2))
    qa = [
        ("1. Mengapa pilihan urutan disimpan di SharedPreferences, sedangkan catatan disimpan di Room?",
         "SharedPreferences dirancang untuk konfigurasi ringan bertipe key-value (seperti sort_order), sedangkan Room (SQLite) cocok untuk entitas terstruktur dengan banyak baris, query terurut, dan operasi CRUD."),
        ("2. Apa hubungan SQLite, Entity, DAO, dan Room pada aplikasi Anda?",
         "SQLite adalah mesin penyimpanan lokal; FacilityNoteEntity mendefinisikan struktur tabel facility_notes; FacilityNoteDao menyediakan kontrak query/CRUD; dan KampusCareDatabase (Room) menjadi lapisan abstraksi yang mengoordinasikan ketiganya."),
        ("3. Bagaimana aplikasi memastikan tombol Ubah memperbarui record yang sama?",
         "RincianFragment mengirim note.id melalui explicit Intent ke FormActivity. FormViewModel memuat record lama dari database, dan Repository menyalin id serta waktuDibuat asli sebelum memanggil dao.update(updated)."),
        ("4. Apa perbedaan data yang bertahan saat rotasi dengan data yang bertahan setelah force stop?",
         "Saat rotasi, input yang belum disimpan bertahan di memori sementara melalui FormViewModel dan SavedStateHandle. Setelah force stop, memori proses dihapus sehingga hanya data persisten di Room (SQLite) dan SharedPreferences yang tersisa."),
        ("5. Tunjukkan alur dari tombol Simpan hingga database dan daftar diperbarui.",
         "Klik Simpan -> FormViewModel.submit() -> FacilityNoteRepository (validasi) -> FacilityNoteDao (insert/update SQLite) -> FormEvent.SaveSuccess menutup FormActivity -> Flow Room memancarkan pembaruan ke MainViewModel dan RecyclerView Adapter."),
        ("6. Tunjukkan satu masalah UI/UX yang diperbaiki berdasarkan pengujian.",
         "Agar formulir tetap terjangkau saat keyboard terbuka, layar sempit, atau mode landscape, seluruh isi FormActivity dan RincianFragment dibungkus NestedScrollView dengan windowSoftInputMode=adjustResize dan tinggi kontrol minimal 48dp."),
        ("7. Lakukan perubahan kecil, misalnya mengubah batas validasi judul, lalu jelaskan bagian kode yang terdampak.",
         "Jika batas minimum judul diubah (misal dari 5 menjadi 8 karakter), bagian terdampak adalah fungsi validate() di FacilityNoteRepository.kt, string bantuan form_helper_judul di strings.xml, dan unit test di FacilityNoteRepositoryTest.kt."),
    ]
    for q, a in qa:
        story.append(Paragraph(f"<b>{q}</b>", body))
        story.append(Paragraph(a, body))

    # 5. Lampiran Screenshot Perangkat
    story.append(Paragraph("5. Lampiran Screenshot Perangkat (5 Layar Utama & Validasi)", h2))
    ss_dir = os.path.join("docs", "screenshots")
    os.makedirs(ss_dir, exist_ok=True)
    expected_ss = [
        ("1_beranda.png", "Layar Beranda"),
        ("2_daftar.png", "Layar Daftar Catatan"),
        ("3_rincian.png", "Layar Rincian Catatan"),
        ("4_form.png", "Layar Formulir Tambah/Ubah"),
        ("5_pengaturan.png", "Layar Pengaturan"),
        ("6_validasi_gagal.png", "Bukti Validasi Gagal"),
    ]
    found_any = False
    for fname, caption in expected_ss:
        fpath = os.path.join(ss_dir, fname)
        if os.path.exists(fpath):
            found_any = True
            story.append(Paragraph(f"<b>{caption}</b>", body))
            story.append(RLImage(fpath, width=7.5 * cm, height=13.5 * cm, kind="proportional"))
            story.append(Spacer(1, 6))
    if not found_any:
        story.append(Paragraph(
            "<i>Belum ada file screenshot perangkat di folder docs/screenshots/. "
            "Setelah menjalankan APK di perangkat Android, simpan screenshot dengan nama: "
            "1_beranda.png, 2_daftar.png, 3_rincian.png, 4_form.png, 5_pengaturan.png, 6_validasi_gagal.png "
            "ke dalam docs/screenshots/, lalu jalankan kembali: python3 generate_laporan.py</i>",
            body
        ))

    doc.build(story)
    print(f"Generated {PDF_NAME}")


if __name__ == "__main__":
    build_pdf()
