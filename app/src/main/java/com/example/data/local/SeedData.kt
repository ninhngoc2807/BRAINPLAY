package com.example.data.local

import com.example.model.Difficulty
import com.example.model.FormulaReferenceItem
import com.example.model.QuestType
import com.example.model.Subject

object SeedData {

    fun defaultProfile(): StudentProfileEntity = StudentProfileEntity(
        id = 1,
        displayName = "Minh Anh",
        gradeLevel = 8,
        xp = 140,
        coins = 120,
        level = 2,
        streakDays = 3,
        lastStudyEpochDay = System.currentTimeMillis() / 86_400_000L,
        avatarHatIndex = 0,
        avatarOutfitIndex = 0,
        unlockedHatsMask = 1,
        unlockedOutfitsMask = 1,
        petName = "Mầm Xanh",
        petHunger = 80,
        petHappiness = 85,
        petEnergy = 90
    )

    fun defaultQuestions(): List<QuestionEntity> {
        fun q(
            grade: Int,
            subject: Subject,
            topic: String,
            diff: Difficulty,
            promptVi: String,
            promptEn: String,
            optsVi: List<String>,
            optsEn: List<String>,
            correct: Int,
            expVi: String,
            expEn: String,
            hintVi: String,
            hintEn: String
        ) = QuestionEntity(
            gradeLevel = grade,
            subjectCode = subject.code,
            topic = topic,
            difficultyCode = diff.code,
            promptVi = promptVi,
            promptEn = promptEn,
            optionsJsonVi = encodeJsonStringList(optsVi),
            optionsJsonEn = encodeJsonStringList(optsEn),
            correctIndex = correct,
            explanationVi = expVi,
            explanationEn = expEn,
            formulaHintVi = hintVi,
            formulaHintEn = hintEn,
            isCustom = false
        )

        return listOf(
            // GRADE 6 - 7 MATH
            q(
                6, Subject.MATH, "Phân số & Tỉ lệ", Difficulty.EASY,
                "Giá trị của biểu thức 3/4 + 5/8 là bao nhiêu?",
                "What is the value of 3/4 + 5/8?",
                listOf("8/12", "11/8", "15/32", "9/8"),
                listOf("8/12", "11/8", "15/32", "9/8"),
                1,
                "Quy đồng mẫu số chung 8: 3/4 = 6/8, suy ra 6/8 + 5/8 = 11/8.",
                "Find common denominator 8: 3/4 = 6/8, so 6/8 + 5/8 = 11/8.",
                "a/b + c/d = (ad + bc) / bd",
                "a/b + c/d = (ad + bc) / bd"
            ),
            q(
                7, Subject.MATH, "Hình học phẳng", Difficulty.EASY,
                "Tổng ba góc trong một tam giác luôn bằng bao nhiêu độ?",
                "What is the sum of interior angles of a triangle?",
                listOf("90°", "180°", "270°", "360°"),
                listOf("90°", "180°", "270°", "360°"),
                1,
                "Định lí tổng ba góc của tam giác phẳng luôn bằng 180°.",
                "The Triangle Sum Theorem states the three interior angles always add up to 180°.",
                "∠A + ∠B + ∠C = 180°",
                "∠A + ∠B + ∠C = 180°"
            ),
            // GRADE 8 MATH
            q(
                8, Subject.MATH, "Hằng đẳng thức", Difficulty.EASY,
                "Khai triển hằng đẳng thức (a + b)² cho kết quả nào?",
                "Expanding (a + b)² yields which expression?",
                listOf("a² + b²", "a² + 2ab + b²", "a² - 2ab + b²", "2a + 2b"),
                listOf("a² + b²", "a² + 2ab + b²", "a² - 2ab + b²", "2a + 2b"),
                1,
                "Bình phương của một tổng: (a + b)² = a² + 2ab + b².",
                "Square of a sum identity: (a + b)² = a² + 2ab + b².",
                "(a + b)² = a² + 2ab + b²",
                "(a + b)² = a² + 2ab + b²"
            ),
            q(
                8, Subject.MATH, "Phương trình bậc nhất", Difficulty.MEDIUM,
                "Nghiệm của phương trình 3x - 7 = 2x + 5 là:",
                "Solve for x: 3x - 7 = 2x + 5",
                listOf("x = 2", "x = 12", "x = -12", "x = 5"),
                listOf("x = 2", "x = 12", "x = -12", "x = 5"),
                1,
                "Chuyển vế: 3x - 2x = 5 + 7 => x = 12.",
                "Move variables to one side: 3x - 2x = 5 + 7 => x = 12.",
                "ax + b = 0 => x = -b/a",
                "ax + b = 0 => x = -b/a"
            ),
            q(
                8, Subject.MATH, "Định lý Pythagore", Difficulty.MEDIUM,
                "Tam giác vuông có hai cạnh góc vuông dài 6 cm và 8 cm. Cạnh huyền dài bao nhiêu?",
                "A right triangle has legs of 6 cm and 8 cm. What is the hypotenuse?",
                listOf("10 cm", "12 cm", "14 cm", "9 cm"),
                listOf("10 cm", "12 cm", "14 cm", "9 cm"),
                0,
                "Áp dụng Pythagore: c = √(6² + 8²) = √(36 + 64) = √100 = 10 cm.",
                "By Pythagoras: c = √(6² + 8²) = √(36 + 64) = √100 = 10 cm.",
                "c² = a² + b²",
                "c² = a² + b²"
            ),
            // GRADE 9 - 10 MATH
            q(
                9, Subject.MATH, "Phương trình bậc hai", Difficulty.MEDIUM,
                "Biệt thức Δ của phương trình x² - 5x + 6 = 0 bằng:",
                "What is the discriminant Δ of x² - 5x + 6 = 0?",
                listOf("1", "25", "-1", "49"),
                listOf("1", "25", "-1", "49"),
                0,
                "Δ = b² - 4ac = (-5)² - 4·1·6 = 25 - 24 = 1.",
                "Δ = b² - 4ac = (-5)² - 4(1)(6) = 25 - 24 = 1.",
                "Δ = b² - 4ac",
                "Δ = b² - 4ac"
            ),
            q(
                10, Subject.MATH, "Hàm số & Đồ thị", Difficulty.MEDIUM,
                "Tọa độ đỉnh của parabol y = x² - 4x + 7 là:",
                "What is the vertex of the parabola y = x² - 4x + 7?",
                listOf("(2, 3)", "(-2, 3)", "(4, 7)", "(2, -3)"),
                listOf("(2, 3)", "(-2, 3)", "(4, 7)", "(2, -3)"),
                0,
                "Hoành độ đỉnh x = -b/(2a) = 4/2 = 2. Thay x = 2 được y = 4 - 8 + 7 = 3.",
                "Vertex x = -b/(2a) = 4/2 = 2. Substitute x = 2 gives y = 4 - 8 + 7 = 3.",
                "I(-b/2a ; -Δ/4a)",
                "Vertex (-b/2a, f(-b/2a))"
            ),
            // GRADE 11 - 12 MATH
            q(
                11, Subject.MATH, "Lượng giác", Difficulty.HARD,
                "Giá trị của sin²(30°) + cos²(30°) bằng bao nhiêu?",
                "What is the value of sin²(30°) + cos²(30°)?",
                listOf("0.5", "1", "√3/2", "2"),
                listOf("0.5", "1", "√3/2", "2"),
                1,
                "Hệ thức lượng giác cơ bản: với mọi góc α, sin²α + cos²α = 1.",
                "Fundamental Pythagorean identity: sin²α + cos²α = 1 for any angle α.",
                "sin²α + cos²α = 1",
                "sin²α + cos²α = 1"
            ),
            q(
                12, Subject.MATH, "Giải tích & Đạo hàm", Difficulty.HARD,
                "Đạo hàm của hàm số f(x) = x³ - 3x² + 5 tại x = 2 là:",
                "What is the derivative of f(x) = x³ - 3x² + 5 at x = 2?",
                listOf("0", "3", "6", "-3"),
                listOf("0", "3", "6", "-3"),
                0,
                "f'(x) = 3x² - 6x. Tại x = 2: f'(2) = 3(4) - 6(2) = 12 - 12 = 0.",
                "f'(x) = 3x² - 6x. At x = 2: f'(2) = 3(4) - 6(2) = 0.",
                "(xⁿ)' = n·xⁿ⁻¹",
                "d/dx(xⁿ) = n·xⁿ⁻¹"
            ),

            // ENGLISH (Grades 6 - 12)
            q(
                6, Subject.ENGLISH, "Present Simple", Difficulty.EASY,
                "Chọn đáp án đúng: 'She ____ to school by bicycle every morning.'",
                "Choose the correct form: 'She ____ to school by bicycle every morning.'",
                listOf("go", "goes", "going", "went"),
                listOf("go", "goes", "going", "went"),
                1,
                "Chủ ngữ ngôi thứ 3 số ít 'She' ở thì hiện tại đơn đi với động từ thêm -es -> 'goes'.",
                "Third-person singular 'She' in Present Simple requires -es -> 'goes'.",
                "S(he/she/it) + V-s/es + every day",
                "He/She/It + V-s/es (habits)"
            ),
            q(
                7, Subject.ENGLISH, "Comparatives", Difficulty.EASY,
                "Điền dạng so sánh hơn đúng: 'This math puzzle is ____ than the last one.'",
                "Complete with the comparative: 'This math puzzle is ____ than the last one.'",
                listOf("easy", "easier", "easiest", "more easy"),
                listOf("easy", "easier", "easiest", "more easy"),
                1,
                "Tính từ ngắn 2 âm tiết tận cùng bằng 'y' (easy) đổi 'y' thành 'i' + 'er' -> 'easier'.",
                "Two-syllable adjectives ending in -y change -y to -ier -> 'easier'.",
                "Short Adj + -er + than",
                "Short Adj + -er + than"
            ),
            q(
                8, Subject.ENGLISH, "Present Perfect", Difficulty.MEDIUM,
                "Hoàn thành câu: 'We ____ in this science club since 2024.'",
                "Complete the sentence: 'We ____ in this science club since 2024.'",
                listOf("are", "were", "have been", "will be"),
                listOf("are", "were", "have been", "will be"),
                2,
                "Dấu hiệu 'since + mốc thời gian' dùng thì Hiện tại hoàn thành: have/has + V3.",
                "'since + point in time' requires Present Perfect: have/has + past participle.",
                "S + have/has + V3 + since/for",
                "S + have/has + V3 + since/for"
            ),
            q(
                8, Subject.ENGLISH, "Passive Voice", Difficulty.MEDIUM,
                "Chuyển sang bị động: 'Students plant trees every spring.'",
                "Convert to passive: 'Students plant trees every spring.'",
                listOf(
                    "Trees are planted by students every spring.",
                    "Trees were planted by students every spring.",
                    "Trees is planted by students every spring.",
                    "Trees planting by students every spring."
                ),
                listOf(
                    "Trees are planted by students every spring.",
                    "Trees were planted by students every spring.",
                    "Trees is planted by students every spring.",
                    "Trees planting by students every spring."
                ),
                0,
                "'Trees' là danh từ số nhiều ở hiện tại đơn -> dùng 'are planted'.",
                "'Trees' is plural in Present Simple passive -> 'are planted'.",
                "S + am/is/are + V3 (+ by O)",
                "S + am/is/are + V3 (+ by O)"
            ),
            q(
                9, Subject.ENGLISH, "Conditionals", Difficulty.MEDIUM,
                "Câu điều kiện loại 2: 'If I ____ wings, I would fly around the world.'",
                "Second Conditional: 'If I ____ wings, I would fly around the world.'",
                listOf("have", "had", "has", "will have"),
                listOf("have", "had", "has", "will have"),
                1,
                "Điều kiện loại 2 diễn tả giả định không có thật ở hiện tại: If + S + V2/ed, S + would + V0.",
                "Second conditional for unreal present: If + past simple, S + would + base verb.",
                "If + S + V2/ed, S + would/could + V0",
                "If + Past Simple, S + would + V0"
            ),
            q(
                10, Subject.ENGLISH, "Relative Clauses", Difficulty.MEDIUM,
                "Chọn đại từ quan hệ phù hợp: 'The scientist ____ discovered radium won two Nobel Prizes.'",
                "Choose the relative pronoun: 'The scientist ____ discovered radium won two Nobel Prizes.'",
                listOf("which", "who", "whom", "whose"),
                listOf("which", "who", "whom", "whose"),
                1,
                "Thay thế cho danh từ chỉ người đóng vai trò chủ ngữ trước động từ 'discovered' -> dùng 'who'.",
                "'who' replaces a person acting as the subject before the verb 'discovered'.",
                "Person (Subject) -> who / that",
                "Person (Subject) -> who / that"
            ),
            q(
                11, Subject.ENGLISH, "Vocabulary & Collocations", Difficulty.HARD,
                "Từ đồng nghĩa với 'resilient' trong ngữ cảnh học tập là gì?",
                "What is the closest synonym for 'resilient' in a learning context?",
                listOf("Fragile", "Adaptable & strong", "Careless", "Temporary"),
                listOf("Fragile", "Adaptable & strong", "Careless", "Temporary"),
                1,
                "'Resilient' nghĩa là kiên cường, nhanh chóng phục hồi và thích nghi sau khó khăn.",
                "'Resilient' means able to recover quickly and adapt strongly after setbacks.",
                "Resilient = bouncing back from difficulty",
                "Resilient = recovering quickly from challenges"
            ),
            q(
                12, Subject.ENGLISH, "Inversion", Difficulty.HARD,
                "Chọn câu đảo ngữ đúng: 'Never ____ such an inspiring lecture.'",
                "Choose the correct inversion: 'Never ____ such an inspiring lecture.'",
                listOf("I have heard", "have I heard", "I heard", "did I heard"),
                listOf("I have heard", "have I heard", "I heard", "did I heard"),
                1,
                "Trạng từ phủ định 'Never' đứng đầu câu -> đảo trợ động từ lên trước chủ ngữ: Never + have + I + V3.",
                "Negative adverb 'Never' at the front triggers auxiliary inversion: Never + have + S + V3.",
                "Negative adverb + Aux + S + V",
                "Negative adverb + Aux + S + V"
            ),

            // SCIENCE (Grades 6 - 12)
            q(
                6, Subject.SCIENCE, "Sinh học tế bào", Difficulty.EASY,
                "Bào quan nào trong tế bào thực vật thực hiện quá trình quang hợp?",
                "Which organelle in plant cells performs photosynthesis?",
                listOf("Ti thể", "Lục lạp", "Nhân tế bào", "Không bào"),
                listOf("Mitochondria", "Chloroplast", "Nucleus", "Vacuole"),
                1,
                "Lục lạp chứa chất diệp lục giúp hấp thụ ánh sáng mặt trời để tổng hợp chất hữu cơ.",
                "Chloroplasts contain chlorophyll to capture sunlight and synthesize glucose.",
                "6CO₂ + 6H₂O -> C₆H₁₂O₆ + 6O₂",
                "6CO₂ + 6H₂O -> C₆H₁₂O₆ + 6O₂"
            ),
            q(
                7, Subject.SCIENCE, "Vật lý chuyển động", Difficulty.EASY,
                "Một xe đạp đi quãng đường 36 km trong 2 giờ. Tốc độ trung bình là:",
                "A bicycle travels 36 km in 2 hours. What is its average speed?",
                listOf("18 km/h", "72 km/h", "34 km/h", "12 km/h"),
                listOf("18 km/h", "72 km/h", "34 km/h", "12 km/h"),
                0,
                "Tốc độ v = s / t = 36 / 2 = 18 km/h.",
                "Speed v = s / t = 36 / 2 = 18 km/h.",
                "v = s / t",
                "v = d / t"
            ),
            q(
                8, Subject.SCIENCE, "Hóa học nguyên tử", Difficulty.MEDIUM,
                "Ký hiệu hóa học của nguyên tố Natri (Sodium) và Kali (Potassium) lần lượt là:",
                "What are the chemical symbols for Sodium and Potassium?",
                listOf("So và Po", "Na và K", "Na và P", "N và K"),
                listOf("So and Po", "Na and K", "Na and P", "N and K"),
                1,
                "Natri (Natrium) ký hiệu là Na, còn Kali (Kalium) ký hiệu là K.",
                "Sodium (Natrium) is Na and Potassium (Kalium) is K.",
                "Na (Z=11), K (Z=19)",
                "Na (Z=11), K (Z=19)"
            ),
            q(
                8, Subject.SCIENCE, "Áp suất & Lực đẩy", Difficulty.MEDIUM,
                "Công thức tính áp suất chất rắn tác dụng lên bề mặt bị ép là:",
                "What is the formula for pressure on a solid surface?",
                listOf("p = F · S", "p = F / S", "p = m / V", "p = d · h"),
                listOf("p = F · S", "p = F / S", "p = m / V", "p = d · h"),
                1,
                "Áp suất bằng độ lớn áp lực F chia cho diện tích bị ép S: p = F / S (đơn vị Pa).",
                "Pressure equals perpendicular force divided by contact area: p = F / S (Pascals).",
                "p = F / S (N/m² = Pa)",
                "P = F / A (N/m² = Pa)"
            ),
            q(
                9, Subject.SCIENCE, "Điện học - Định luật Ôm", Difficulty.MEDIUM,
                "Đặt hiệu điện thế 12V vào hai đầu điện trở 4Ω. Cường độ dòng điện chạy qua là:",
                "A 12V voltage is applied across a 4Ω resistor. What is the current?",
                listOf("3 A", "48 A", "0.33 A", "8 A"),
                listOf("3 A", "48 A", "0.33 A", "8 A"),
                0,
                "Theo định luật Ôm: I = U / R = 12 / 4 = 3 A.",
                "By Ohm's Law: I = V / R = 12 / 4 = 3 A.",
                "I = U / R",
                "I = V / R"
            ),
            q(
                10, Subject.SCIENCE, "Động lực học", Difficulty.MEDIUM,
                "Vật khối lượng 5 kg chuyển động với gia tốc 2 m/s². Hợp lực tác dụng lên vật là:",
                "A 5 kg object accelerates at 2 m/s². What is the net force?",
                listOf("2.5 N", "7 N", "10 N", "25 N"),
                listOf("2.5 N", "7 N", "10 N", "25 N"),
                2,
                "Theo định luật II Newton: F = m · a = 5 · 2 = 10 N.",
                "By Newton's Second Law: F = m · a = 5 · 2 = 10 N.",
                "F = m · a",
                "F = m · a"
            ),
            q(
                11, Subject.SCIENCE, "Hóa hữu cơ & pH", Difficulty.HARD,
                "Dung dịch có giá trị pH = 2 mang tính chất gì?",
                "What property does a solution with pH = 2 have?",
                listOf("Kiềm mạnh", "Trung tính", "Axit mạnh", "Lưỡng tính"),
                listOf("Strong base", "Neutral", "Strong acid", "Amphoteric"),
                2,
                "Thang pH < 7 là môi trường axit; pH càng nhỏ tính axit càng mạnh.",
                "pH < 7 indicates acidity; lower values represent stronger acids.",
                "pH < 7 (Axit) | pH = 7 (Trung tính) | pH > 7 (Bazơ)",
                "pH < 7 (Acid) | pH = 7 (Neutral) | pH > 7 (Base)"
            ),
            q(
                12, Subject.SCIENCE, "Vật lý hạt nhân & Năng lượng", Difficulty.HARD,
                "Trong công thức nổi tiếng của Einstein E = mc², đại lượng c biểu thị cho:",
                "In Einstein's E = mc², what does c represent?",
                listOf("Nhiệt dung riêng", "Tốc độ ánh sáng trong chân không", "Hằng số Planck", "Điện tích nguyên tố"),
                listOf("Specific heat", "Speed of light in vacuum", "Planck constant", "Elementary charge"),
                1,
                "c là tốc độ ánh sáng trong chân không (~ 3×10⁸ m/s).",
                "c is the speed of light in a vacuum (~ 3×10⁸ m/s).",
                "E = m·c² (c ≈ 3×10⁸ m/s)",
                "E = m·c² (c ≈ 3×10⁸ m/s)"
            ),

            // LOGIC (Grades 6 - 12)
            q(
                6, Subject.LOGIC, "Dãy số quy luật", Difficulty.EASY,
                "Số tiếp theo trong dãy: 2, 6, 12, 20, 30, ___ là số nào?",
                "What is the next number in the sequence: 2, 6, 12, 20, 30, ___?",
                listOf("36", "40", "42", "44"),
                listOf("36", "40", "42", "44"),
                2,
                "Hiệu các số liên tiếp tăng dần: +4, +6, +8, +10, nên tiếp theo là +12 -> 30 + 12 = 42.",
                "Differences increase by 2 each step: +4, +6, +8, +10, so next is +12 -> 42.",
                "n × (n + 1)",
                "n × (n + 1)"
            ),
            q(
                7, Subject.LOGIC, "Suy luận logic", Difficulty.EASY,
                "An cao hơn Bình. Chi thấp hơn Bình. Ai là người cao nhất?",
                "An is taller than Binh. Chi is shorter than Binh. Who is tallest?",
                listOf("An", "Bình", "Chi", "Không xác định được"),
                listOf("An", "Binh", "Chi", "Cannot be determined"),
                0,
                "Thứ tự chiều cao giảm dần: An > Bình > Chi, nên An cao nhất.",
                "Height order: An > Binh > Chi, so An is the tallest.",
                "Sắp xếp theo thứ tự bắc cầu A > B > C",
                "Use transitive ordering A > B > C"
            ),
            q(
                8, Subject.LOGIC, "Tổ hợp đếm nhanh", Difficulty.MEDIUM,
                "Có 4 bạn bắt tay nhau, mỗi cặp chỉ bắt tay đúng 1 lần. Có tất cả bao nhiêu cái bắt tay?",
                "4 friends shake hands once with every other friend. How many handshakes occur?",
                listOf("4", "6", "8", "12"),
                listOf("4", "6", "8", "12"),
                1,
                "Số cái bắt tay = n(n-1)/2 = 4×3/2 = 6 cái bắt tay.",
                "Total handshakes = n(n-1)/2 = 4×3/2 = 6.",
                "C(n, 2) = n(n - 1) / 2",
                "C(n, 2) = n(n - 1) / 2"
            ),
            q(
                9, Subject.LOGIC, "Hệ nhị phân", Difficulty.MEDIUM,
                "Số nhị phân 1011₂ tương ứng với số nào trong hệ thập phân?",
                "What decimal number does binary 1011₂ represent?",
                listOf("9", "10", "11", "13"),
                listOf("9", "10", "11", "13"),
                2,
                "1011₂ = 1×8 + 0×4 + 1×2 + 1×1 = 8 + 2 + 1 = 11.",
                "1011₂ = 1×8 + 0×4 + 1×2 + 1×1 = 11.",
                "Σ bᵢ · 2ⁱ",
                "Sum of bit × 2^position"
            ),
            q(
                10, Subject.LOGIC, "Xác suất cơ bản", Difficulty.MEDIUM,
                "Tung một con xúc xắc 6 mặt cân đối. Xác suất ra mặt có số chấm chẵn là:",
                "Roll a fair 6-sided die. What is the probability of rolling an even number?",
                listOf("1/6", "1/3", "1/2", "2/3"),
                listOf("1/6", "1/3", "1/2", "2/3"),
                2,
                "Các mặt chẵn là {2, 4, 6} (3 kết quả) trên tổng 6 kết quả -> 3/6 = 1/2.",
                "Even faces are {2, 4, 6} (3 out of 6) -> 3/6 = 1/2.",
                "P(A) = n(A) / n(Ω)",
                "P(A) = favorable / total"
            ),
            q(
                11, Subject.LOGIC, "Tư duy thuật toán", Difficulty.HARD,
                "Thuật toán tìm kiếm nhị phân (Binary Search) trên mảng đã sắp xếp 64 phần tử cần tối đa khoảng bao nhiêu bước so sánh?",
                "Approximately how many comparisons at most does Binary Search need on a sorted array of 64 items?",
                listOf("6 - 7 bước", "16 bước", "32 bước", "64 bước"),
                listOf("6 - 7 steps", "16 steps", "32 steps", "64 steps"),
                0,
                "Độ phức tạp O(log₂ n): log₂(64) = 6, nên chỉ cần tối đa 6–7 lần chia đôi.",
                "Time complexity O(log₂ n): log₂(64) = 6, requiring at most 6–7 comparisons.",
                "O(log₂ N)",
                "O(log₂ N)"
            ),
            q(
                12, Subject.LOGIC, "Mệnh đề logic", Difficulty.HARD,
                "Mệnh đề phủ định của 'Mọi học sinh đều thích toán' là:",
                "What is the logical negation of 'All students like math'?",
                listOf(
                    "Không học sinh nào thích toán",
                    "Tồn tại ít nhất một học sinh không thích toán",
                    "Mọi học sinh đều ghét toán",
                    "Hầu hết học sinh thích toán"
                ),
                listOf(
                    "No student likes math",
                    "There exists at least one student who does not like math",
                    "All students hate math",
                    "Most students like math"
                ),
                1,
                "Phủ định của lượng từ 'với mọi' (∀) là 'tồn tại' (∃) kết hợp phủ định vị từ.",
                "The negation of ∀x P(x) is ∃x ¬P(x): at least one counterexample exists.",
                "¬(∀x P(x)) ⇔ ∃x ¬P(x)",
                "¬(∀x P(x)) ⇔ ∃x ¬P(x)"
            ),

            // ELEMENTARY GRADES 1 - 5 (MATH, ENGLISH, SCIENCE, LOGIC)
            q(
                1, Subject.MATH, "Cộng trừ phạm vi 20", Difficulty.EASY,
                "Bạn Lan có 8 quả táo, mẹ cho thêm 7 quả nữa. Lan có tất cả bao nhiêu quả táo?",
                "Lan has 8 apples and gets 7 more. How many apples does she have in total?",
                listOf("13 quả", "14 quả", "15 quả", "16 quả"),
                listOf("13 apples", "14 apples", "15 apples", "16 apples"),
                2,
                "8 + 7 = 15 quả táo.",
                "8 + 7 = 15 apples.",
                "8 + 7 = (8 + 2) + 5 = 15",
                "8 + 7 = (8 + 2) + 5 = 15"
            ),
            q(
                2, Subject.MATH, "Bảng nhân cơ bản", Difficulty.EASY,
                "Kết quả của phép tính 5 × 6 + 12 là bao nhiêu?",
                "What is 5 × 6 + 12?",
                listOf("32", "40", "42", "48"),
                listOf("32", "40", "42", "48"),
                2,
                "Thực hiện nhân trước, cộng sau: 5 × 6 = 30, sau đó 30 + 12 = 42.",
                "Multiply first, then add: 5 × 6 = 30, then 30 + 12 = 42.",
                "Nhân chia trước, cộng trừ sau",
                "Multiply/Divide before Add/Subtract"
            ),
            q(
                3, Subject.MATH, "Chu vi hình vuông", Difficulty.EASY,
                "Một mảnh vườn hình vuông có cạnh dài 9 m. Chu vi của mảnh vườn là:",
                "A square garden has sides of 9 m. What is its perimeter?",
                listOf("18 m", "27 m", "36 m", "81 m"),
                listOf("18 m", "27 m", "36 m", "81 m"),
                2,
                "Chu vi hình vuông = cạnh × 4 = 9 × 4 = 36 m.",
                "Perimeter of a square = side × 4 = 9 × 4 = 36 m.",
                "P = a × 4",
                "P = a × 4"
            ),
            q(
                4, Subject.MATH, "Diện tích hình chữ nhật", Difficulty.EASY,
                "Hình chữ nhật có chiều dài 14 cm và chiều rộng 6 cm. Diện tích bằng:",
                "A rectangle is 14 cm long and 6 cm wide. What is its area?",
                listOf("20 cm²", "40 cm²", "84 cm²", "72 cm²"),
                listOf("20 cm²", "40 cm²", "84 cm²", "72 cm²"),
                2,
                "Diện tích hình chữ nhật = dài × rộng = 14 × 6 = 84 cm².",
                "Area = length × width = 14 × 6 = 84 cm².",
                "S = a × b",
                "A = l × w"
            ),
            q(
                5, Subject.MATH, "Tỉ số phần trăm", Difficulty.MEDIUM,
                "25% của 200.000 đồng là bao nhiêu?",
                "What is 25% of 200,000?",
                listOf("25.000", "40.000", "50.000", "75.000"),
                listOf("25,000", "40,000", "50,000", "75,000"),
                2,
                "25% = 1/4, nên 200.000 × 25 / 100 = 50.000.",
                "25% equals 1/4, so 200,000 × 0.25 = 50,000.",
                "p% của A = A × p / 100",
                "p% of A = A × p / 100"
            ),
            q(
                1, Subject.ENGLISH, "Basic Colors & Animals", Difficulty.EASY,
                "Từ tiếng Anh nào có nghĩa là 'Con mèo'?",
                "Which word means a small furry pet that meows?",
                listOf("Dog", "Cat", "Bird", "Fish"),
                listOf("Dog", "Cat", "Bird", "Fish"),
                1,
                "'Cat' nghĩa là con mèo, 'Dog' là con chó.",
                "A cat is a small furry pet that meows.",
                "Cat = Con mèo",
                "Cat = meow"
            ),
            q(
                2, Subject.ENGLISH, "Days of the Week", Difficulty.EASY,
                "Ngày ngay sau thứ Sáu (Friday) là ngày nào?",
                "Which day comes right after Friday?",
                listOf("Thursday", "Saturday", "Sunday", "Monday"),
                listOf("Thursday", "Saturday", "Sunday", "Monday"),
                1,
                "Thứ tự cuối tuần: Friday -> Saturday -> Sunday.",
                "Weekend sequence: Friday -> Saturday -> Sunday.",
                "Mon - Tue - Wed - Thu - Fri - Sat - Sun",
                "Mon - Tue - Wed - Thu - Fri - Sat - Sun"
            ),
            q(
                3, Subject.ENGLISH, "Prepositions of Place", Difficulty.EASY,
                "Chọn giới từ đúng: 'The books are ____ the table.'",
                "Choose the correct preposition: 'The books are ____ the table.'",
                listOf("on", "between", "into", "at"),
                listOf("on", "between", "into", "at"),
                0,
                "Đặt ở trên bề mặt bàn dùng giới từ 'on'.",
                "Use 'on' for something resting on a surface.",
                "on = ở trên bề mặt",
                "on = on top of a surface"
            ),
            q(
                4, Subject.ENGLISH, "Past Simple Irregular", Difficulty.MEDIUM,
                "Chia động từ: 'Yesterday, my class ____ to the Science Museum.'",
                "Fill in the blank: 'Yesterday, my class ____ to the Science Museum.'",
                listOf("go", "goes", "went", "going"),
                listOf("go", "goes", "went", "going"),
                2,
                "'Yesterday' là dấu hiệu quá khứ đơn; quá khứ của 'go' là 'went'.",
                "'Yesterday' signals Past Simple; the past tense of 'go' is 'went'.",
                "go -> went -> gone",
                "go -> went -> gone"
            ),
            q(
                5, Subject.ENGLISH, "Question Words", Difficulty.EASY,
                "Từ để hỏi nào dùng để hỏi về thời gian?",
                "Which question word asks about time?",
                listOf("Where", "When", "Who", "Why"),
                listOf("Where", "When", "Who", "Why"),
                1,
                "'When' (Khi nào) dùng để hỏi thời gian; 'Where' hỏi nơi chốn.",
                "'When' asks about time; 'Where' asks about place.",
                "When = Khi nào | Where = Ở đâu",
                "When = time | Where = place"
            ),
            q(
                2, Subject.SCIENCE, "Hệ Mặt Trời", Difficulty.EASY,
                "Hành tinh nào được mệnh danh là 'Hành tinh Đỏ' trong Hệ Mặt Trời?",
                "Which planet is known as the 'Red Planet'?",
                listOf("Sao Kim", "Sao Hỏa", "Sao Mộc", "Sao Thổ"),
                listOf("Venus", "Mars", "Jupiter", "Saturn"),
                1,
                "Sao Hỏa (Mars) có bề mặt giàu oxit sắt tạo màu đỏ cam đặc trưng.",
                "Mars has iron oxide dust on its surface, giving it a reddish look.",
                "Mercury - Venus - Earth - Mars",
                "Mercury - Venus - Earth - Mars"
            ),
            q(
                3, Subject.SCIENCE, "Vòng tuần hoàn nước", Difficulty.EASY,
                "Nước trên mặt sông, biển chuyển thành hơi bay lên cao nhờ ánh nắng mặt trời gọi là quá trình gì?",
                "What is the process of liquid water turning into water vapor due to heat?",
                listOf("Ngưng tụ", "Bay hơi", "Đông đặc", "Kết tủa"),
                listOf("Condensation", "Evaporation", "Freezing", "Precipitation"),
                1,
                "Nước nóng lên chuyển từ thể lỏng sang thể khí gọi là sự bay hơi (Evaporation).",
                "Heating turns liquid water into vapor — this is Evaporation.",
                "Lỏng -> Khí = Bay hơi",
                "Liquid -> Gas = Evaporation"
            ),
            q(
                4, Subject.SCIENCE, "Dinh dưỡng & Thực vật", Difficulty.EASY,
                "Bộ phận nào của cây giúp hút nước và muối khoáng từ đất?",
                "Which part of a plant absorbs water and minerals from soil?",
                listOf("Lá cây", "Hoa", "Rễ cây", "Quả"),
                listOf("Leaves", "Flowers", "Roots", "Fruit"),
                2,
                "Rễ cây bám sâu vào đất để hút nước, muối khoáng và giữ vững thân cây.",
                "Roots anchor the plant and absorb water and minerals from soil.",
                "Rễ hút nước · Lá quang hợp",
                "Roots absorb · Leaves photosynthesize"
            ),
            q(
                5, Subject.SCIENCE, "Thể của chất", Difficulty.MEDIUM,
                "Ở áp suất chuẩn, nước tinh khiết sôi ở nhiệt độ bao nhiêu độ C?",
                "At standard pressure, at what temperature does pure water boil?",
                listOf("0°C", "50°C", "100°C", "120°C"),
                listOf("0°C", "50°C", "100°C", "120°C"),
                2,
                "Nước tinh khiết đóng băng ở 0°C và sôi ở 100°C (ở áp suất 1 atm).",
                "Pure water freezes at 0°C and boils at 100°C at 1 atm.",
                "Đông đặc: 0°C | Sôi: 100°C",
                "Freezes: 0°C | Boils: 100°C"
            ),
            q(
                3, Subject.LOGIC, "Đếm hình thông minh", Difficulty.EASY,
                "Một đồng hồ hiện đang chỉ 3 giờ đúng. Kim giờ và kim phút tạo thành góc bao nhiêu độ?",
                "A clock reads 3:00. What angle do the hour and minute hands form?",
                listOf("45°", "60°", "90°", "180°"),
                listOf("45°", "60°", "90°", "180°"),
                2,
                "Mỗi giờ cách nhau 360° / 12 = 30°. Từ 12 đến 3 là 3 × 30° = 90° (góc vuông).",
                "Each hour mark is 360° / 12 = 30°. Three hours = 3 × 30° = 90°.",
                "12 giờ = 360° -> 1 giờ = 30°",
                "12 hours = 360° -> 1 hour = 30°"
            ),
            q(
                5, Subject.LOGIC, "Bài toán trồng cây", Difficulty.MEDIUM,
                "Trên đoạn đường thẳng dài 40 m, người ta trồng cây ở cả hai đầu đường, hai cây liên tiếp cách nhau 5 m. Có tất cả bao nhiêu cây?",
                "Along a 40 m straight path, trees are planted every 5 m starting at both ends. How many trees are there?",
                listOf("7 cây", "8 cây", "9 cây", "10 cây"),
                listOf("7 trees", "8 trees", "9 trees", "10 trees"),
                2,
                "Trồng cả hai đầu: Số cây = số khoảng + 1 = 40 / 5 + 1 = 8 + 1 = 9 cây.",
                "With trees at both ends: trees = intervals + 1 = 40 / 5 + 1 = 9 trees.",
                "Số cây (cả 2 đầu) = Độ dài / Khoảng cách + 1",
                "Trees (both ends) = Length / Spacing + 1"
            ),

            // EXTRA MIDDLE & HIGH SCHOOL QUESTIONS (GRADES 6 - 12)
            q(
                6, Subject.MATH, "Số nguyên tố", Difficulty.EASY,
                "Số nào dưới đây là số nguyên tố chẵn duy nhất?",
                "Which number is the only even prime number?",
                listOf("0", "2", "4", "6"),
                listOf("0", "2", "4", "6"),
                1,
                "Số 2 chỉ có đúng hai ước dương là 1 và chính nó, mọi số chẵn lớn hơn 2 đều chia hết cho 2.",
                "2 has only two positive divisors (1 and 2); any larger even number is divisible by 2.",
                "Số nguyên tố > 1 chỉ chia hết cho 1 và chính nó",
                "Prime > 1 has exactly two divisors"
            ),
            q(
                7, Subject.MATH, "Tỉ lệ thức", Difficulty.MEDIUM,
                "Tìm x biết x / 6 = 5 / 3:",
                "Find x if x / 6 = 5 / 3:",
                listOf("8", "9", "10", "12"),
                listOf("8", "9", "10", "12"),
                2,
                "Nhân chéo: 3x = 6 × 5 = 30 => x = 10.",
                "Cross-multiply: 3x = 30 => x = 10.",
                "a/b = c/d => a·d = b·c",
                "a/b = c/d => a·d = b·c"
            ),
            q(
                9, Subject.MATH, "Hình tròn & Số Pi", Difficulty.MEDIUM,
                "Diện tích hình tròn có bán kính R = 5 cm là (lấy π ≈ 3,14):",
                "What is the area of a circle with radius R = 5 cm (π ≈ 3.14)?",
                listOf("31.4 cm²", "78.5 cm²", "15.7 cm²", "25 cm²"),
                listOf("31.4 cm²", "78.5 cm²", "15.7 cm²", "25 cm²"),
                1,
                "S = π · R² = 3,14 × 5² = 3,14 × 25 = 78,5 cm².",
                "Area = π · R² = 3.14 × 25 = 78.5 cm².",
                "S = π · R²  |  C = 2πR",
                "Area = π · R²  |  Circumference = 2πR"
            ),
            q(
                10, Subject.MATH, "Vectơ mặt phẳng", Difficulty.MEDIUM,
                "Cho vectơ u = (3, -4). Độ dài (mô-đun) của vectơ u là:",
                "Given vector u = (3, -4), what is its magnitude |u|?",
                listOf("1", "5", "7", "25"),
                listOf("1", "5", "7", "25"),
                1,
                "|u| = √(3² + (-4)²) = √(9 + 16) = √25 = 5.",
                "|u| = √(3² + (-4)²) = √25 = 5.",
                "|u| = √(x² + y²)",
                "|u| = √(x² + y²)"
            ),
            q(
                11, Subject.MATH, "Logarit cơ bản", Difficulty.HARD,
                "Giá trị của log₂(32) bằng bao nhiêu?",
                "What is the value of log₂(32)?",
                listOf("4", "5", "6", "16"),
                listOf("4", "5", "6", "16"),
                1,
                "Vì 2⁵ = 32 nên log₂(32) = 5.",
                "Since 2⁵ = 32, log₂(32) = 5.",
                "logₐ(aⁿ) = n",
                "logₐ(aⁿ) = n"
            ),
            q(
                12, Subject.MATH, "Tích phân cơ bản", Difficulty.HARD,
                "Nguyên hàm của hàm số f(x) = 2x là:",
                "What is the antiderivative of f(x) = 2x?",
                listOf("2 + C", "x² + C", "2x² + C", "x + C"),
                listOf("2 + C", "x² + C", "2x² + C", "x + C"),
                1,
                "Vì (x²)' = 2x nên ∫2x dx = x² + C.",
                "Because d/dx(x²) = 2x, ∫2x dx = x² + C.",
                "∫xⁿ dx = xⁿ⁺¹/(n+1) + C",
                "∫xⁿ dx = xⁿ⁺¹/(n+1) + C"
            ),
            q(
                7, Subject.ENGLISH, "Modal Verbs", Difficulty.EASY,
                "Chọn từ đúng: 'You ____ wear a helmet when riding a motorbike.'",
                "Choose the best modal: 'You ____ wear a helmet when riding a motorbike.'",
                listOf("must", "can't", "shouldn't", "might not"),
                listOf("must", "can't", "shouldn't", "might not"),
                0,
                "'must' diễn tả quy định bắt buộc vì an toàn giao thông.",
                "'must' expresses a strong obligation or safety rule.",
                "must = phải (bắt buộc)",
                "must = strong obligation"
            ),
            q(
                9, Subject.ENGLISH, "Reported Speech", Difficulty.MEDIUM,
                "Chuyển sang gián tiếp: Nam said, 'I am studying now.'",
                "Convert to reported speech: Nam said, 'I am studying now.'",
                listOf(
                    "Nam said he is studying now.",
                    "Nam said he was studying then.",
                    "Nam said I was studying then.",
                    "Nam said he studied now."
                ),
                listOf(
                    "Nam said he is studying now.",
                    "Nam said he was studying then.",
                    "Nam said I was studying then.",
                    "Nam said he studied now."
                ),
                1,
                "Lùi thì hiện tại tiếp diễn -> quá khứ tiếp diễn, đổi 'I' -> 'he' và 'now' -> 'then'.",
                "Backshift am studying -> was studying, 'I' -> 'he', 'now' -> 'then'.",
                "Present Cont. -> Past Cont., now -> then",
                "Present Cont. -> Past Cont., now -> then"
            ),
            q(
                10, Subject.ENGLISH, "Idioms for Learning", Difficulty.MEDIUM,
                "Thành ngữ 'Hit the books' mang ý nghĩa gì?",
                "What does the idiom 'Hit the books' mean?",
                listOf("Đánh rơi sách", "Bắt đầu học tập chăm chỉ", "Đóng sách lại", "Mua sách mới"),
                listOf("Drop books", "Study very hard", "Close the book", "Buy new books"),
                1,
                "'Hit the books' là thành ngữ phổ biến chỉ việc tập trung ôn bài/học chăm.",
                "'Hit the books' is a common idiom meaning to start studying seriously.",
                "hit the books = study hard",
                "hit the books = study hard"
            ),
            q(
                8, Subject.SCIENCE, "Lực đẩy Ác-si-mét", Difficulty.MEDIUM,
                "Lực đẩy Ác-si-mét tác dụng lên vật nhúng trong chất lỏng tính bằng công thức:",
                "Archimedes' buoyant force on a submerged object is:",
                listOf("F_A = d · V", "F_A = m · g", "F_A = p · S", "F_A = F / t"),
                listOf("F_A = d · V", "F_A = m · g", "F_A = p · S", "F_A = F / t"),
                0,
                "F_A = d · V, với d là trọng lượng riêng chất lỏng và V là thể tích phần chất lỏng bị chiếm chỗ.",
                "Buoyant force equals fluid specific weight times displaced volume: F = ρ·g·V.",
                "F_A = d · V (V: thể tích phần chìm)",
                "F_b = ρ · g · V_displaced"
            ),
            q(
                10, Subject.SCIENCE, "Di truyền học (DNA)", Difficulty.MEDIUM,
                "Bốn loại đơn phân (nucleotit) cấu tạo nên phân tử ADN gồm:",
                "What are the four nucleotide bases in DNA?",
                listOf("A, U, G, X", "A, T, G, C", "A, B, C, D", "C, H, O, N"),
                listOf("A, U, G, X", "A, T, G, C", "A, B, C, D", "C, H, O, N"),
                1,
                "ADN gồm A (Adenin), T (Timin), G (Guanin), C (Xitozin); ARN thay T bằng U.",
                "DNA pairs Adenine (A) with Thymine (T), and Guanine (G) with Cytosine (C).",
                "ADN: A-T, G-C | ARN có U thay T",
                "DNA: A-T, G-C | RNA uses U instead of T"
            ),
            q(
                11, Subject.SCIENCE, "Quang học - Thấu kính", Difficulty.HARD,
                "Tia sáng đi qua quang tâm O của một thấu kính mỏng sẽ:",
                "A light ray passing through the optical center O of a thin lens:",
                listOf("Bị phản xạ ngược lại", "Truyền thẳng không đổi hướng", "Đi qua tiêu điểm F", "Bị hấp thụ hoàn toàn"),
                listOf("Reflects backward", "Continues straight without bending", "Passes through focus F", "Gets absorbed"),
                1,
                "Mọi tia sáng đi qua quang tâm O của thấu kính hội tụ hay phân kỳ đều truyền thẳng.",
                "Any ray passing through the optical center O continues straight without deviation.",
                "Tia qua quang tâm O -> truyền thẳng",
                "Ray through optical center O -> undeflected"
            ),
            q(
                8, Subject.LOGIC, "Cổng Logic (AND / OR)", Difficulty.MEDIUM,
                "Trong mạch logic, phép toán (1 AND 0) OR 1 cho kết quả bằng:",
                "In Boolean logic, what is the result of (1 AND 0) OR 1?",
                listOf("0", "1", "2", "Không xác định"),
                listOf("0", "1", "2", "Undefined"),
                1,
                "1 AND 0 = 0, sau đó 0 OR 1 = 1.",
                "1 AND 0 = 0, and 0 OR 1 = 1.",
                "AND: cả 2 = 1 mới ra 1 | OR: chỉ cần 1 cái = 1",
                "AND needs both 1 | OR needs at least one 1"
            ),
            q(
                12, Subject.LOGIC, "Độ phức tạp sắp xếp", Difficulty.HARD,
                "Độ phức tạp thời gian trung bình của thuật toán QuickSort / MergeSort trên N phần tử là:",
                "What is the average time complexity of MergeSort on N elements?",
                listOf("O(N)", "O(N log N)", "O(N²)", "O(2^N)"),
                listOf("O(N)", "O(N log N)", "O(N²)", "O(2^N)"),
                1,
                "Các thuật toán chia để trị như MergeSort có độ phức tạp trung bình O(N log N).",
                "Divide-and-conquer sorts like MergeSort run in O(N log N) average time.",
                "Divide & Conquer -> O(N log N)",
                "Divide & Conquer -> O(N log N)"
            )
        )
    }

    fun defaultFlashcards(): List<FlashcardEntity> {
        fun f(
            subject: Subject,
            grade: Int,
            frontVi: String,
            frontEn: String,
            backVi: String,
            backEn: String,
            hintVi: String,
            hintEn: String
        ) = FlashcardEntity(
            subjectCode = subject.code,
            gradeLevel = grade,
            frontVi = frontVi,
            frontEn = frontEn,
            backVi = backVi,
            backEn = backEn,
            hintVi = hintVi,
            hintEn = hintEn,
            nextReviewAt = 0L
        )

        return listOf(
            f(Subject.MATH, 8, "Hằng đẳng thức (a - b)²", "Identity (a - b)²", "a² - 2ab + b²", "a² - 2ab + b²", "Bình phương của một hiệu", "Square of a difference"),
            f(Subject.MATH, 8, "Hiệu hai bình phương: a² - b²", "Difference of squares: a² - b²", "(a - b)(a + b)", "(a - b)(a + b)", "Nhân tổng với hiệu", "Product of sum and difference"),
            f(Subject.MATH, 9, "Công thức nghiệm phương trình bậc 2", "Quadratic Formula", "x = (-b ± √Δ) / (2a), với Δ = b² - 4ac", "x = (-b ± √Δ) / (2a), where Δ = b² - 4ac", "Áp dụng khi a ≠ 0 và Δ ≥ 0", "Valid when a ≠ 0 and Δ ≥ 0"),
            f(Subject.MATH, 10, "Định lý Vi-ét (x₁ + x₂ và x₁·x₂)", "Vieta's Formulas", "x₁ + x₂ = -b/a ; x₁·x₂ = c/a", "x₁ + x₂ = -b/a ; x₁·x₂ = c/a", "Tổng và tích hai nghiệm", "Sum and product of roots"),
            f(Subject.MATH, 11, "Đạo hàm của sin(x) và cos(x)", "Derivatives of sin(x) and cos(x)", "(sin x)' = cos x ; (cos x)' = -sin x", "d/dx(sin x) = cos x ; d/dx(cos x) = -sin x", "Nhớ dấu trừ ở đạo hàm cos", "Remember the minus sign for cos"),
            f(Subject.ENGLISH, 7, "Resilient (adj)", "Resilient (adj)", "Kiên cường, có khả năng phục hồi nhanh sau khó khăn", "Able to withstand or recover quickly from difficult conditions", "Ví dụ: A resilient learner", "Example: A resilient learner"),
            f(Subject.ENGLISH, 8, "Breakthrough (n)", "Breakthrough (n)", "Bước đột phá, phát kiến quan trọng", "A sudden, dramatic, and important discovery or development", "Thường đi với 'make a...'", "Collocation: make a breakthrough"),
            f(Subject.ENGLISH, 9, "Put off (phrasal verb)", "Put off (phrasal verb)", "Trì hoãn (= postpone)", "To delay or postpone an event or task", "Don't put off studying!", "Don't put off your homework!"),
            f(Subject.ENGLISH, 10, "Sustainable (adj)", "Sustainable (adj)", "Bền vững, thân thiện lâu dài", "Able to be maintained at a certain rate or level without depleting resources", "Sustainable development", "Sustainable energy"),
            f(Subject.SCIENCE, 8, "Công thức tính Khối lượng riêng", "Density Formula", "D = m / V (kg/m³ hoặc g/cm³)", "ρ = m / V (mass divided by volume)", "Đo bằng tỷ số khối lượng trên thể tích", "Mass per unit volume"),
            f(Subject.SCIENCE, 9, "Công thức Công suất điện", "Electrical Power Formula", "P = U · I = I²R = U²/R (Watt)", "P = V · I = I²R = V²/R (Watts)", "Đơn vị là Oát (W)", "Measured in Watts (W)"),
            f(Subject.SCIENCE, 10, "Động năng của vật chuyển động", "Kinetic Energy Formula", "Wđ = ½ · m · v² (Joule)", "KE = ½ · m · v² (Joules)", "Tỉ lệ với bình phương vận tốc", "Proportional to velocity squared"),
            f(Subject.LOGIC, 8, "Dãy số Fibonacci", "Fibonacci Sequence", "Mỗi số bằng tổng hai số đứng ngay trước: 1, 1, 2, 3, 5, 8, 13...", "Each term is the sum of the two preceding ones: 1, 1, 2, 3, 5, 8, 13...", "F(n) = F(n-1) + F(n-2)", "F(n) = F(n-1) + F(n-2)"),
            f(Subject.LOGIC, 9, "Độ phức tạp O(log n)", "O(log n) Complexity", "Mỗi bước giảm một nửa không gian tìm kiếm", "Search space halves at each iteration", "Điển hình: Tìm kiếm nhị phân", "Example: Binary Search"),
            f(Subject.MATH, 4, "Diện tích hình thang", "Trapezoid Area", "S = ((a + b) × h) / 2", "A = ((a + b) × h) / 2", "Trung bình cộng 2 đáy nhân chiều cao", "Average of bases times height"),
            f(Subject.MATH, 6, "Ước chung lớn nhất (ƯCLN)", "Greatest Common Divisor (GCD)", "Số lớn nhất cùng là ước của hai số (Euclid: gcd(a,b) = gcd(b, a%b))", "Largest integer dividing both numbers evenly", "Dùng rút gọn phân số tối giản", "Used to simplify fractions"),
            f(Subject.MATH, 12, "Logarit tích & thương", "Logarithm Product/Quotient", "log(a·b) = log a + log b  |  log(a/b) = log a - log b", "log(a·b) = log a + log b  |  log(a/b) = log a - log b", "Biến phép nhân thành phép cộng", "Turns multiplication into addition"),
            f(Subject.ENGLISH, 5, "Although vs Despite", "Although vs Despite", "Although + S + V (Mệnh đề)  |  Despite + N/V-ing", "Although + Clause  |  Despite + Noun/Gerund", "Đều mang nghĩa 'Mặc dù'", "Both express contrast"),
            f(Subject.ENGLISH, 11, "Procrastinate (v)", "Procrastinate (v)", "Trì hoãn, chần chừ việc cần làm", "To delay or postpone action habitually", "Break procrastination with Pomodoro!", "Beat procrastination with Pomodoro!"),
            f(Subject.ENGLISH, 12, "Ubiquitous (adj)", "Ubiquitous (adj)", "Có mặt ở khắp mọi nơi, phổ biến rộng rãi", "Present, appearing, or found everywhere", "Smartphones are ubiquitous today.", "Smartphones are ubiquitous today."),
            f(Subject.SCIENCE, 5, "Quá trình Quang hợp", "Photosynthesis", "Lá cây dùng ánh sáng, CO₂ và H₂O tạo tinh bột và khí Oxy", "Plants convert sunlight, CO₂, and water into glucose & O₂", "Diễn ra tại lục lạp", "Happens in chloroplasts"),
            f(Subject.SCIENCE, 10, "Định luật Bảo toàn Năng lượng", "Conservation of Energy", "Năng lượng không tự sinh ra hoặc mất đi, chỉ chuyển từ dạng này sang dạng khác", "Energy cannot be created or destroyed, only transformed", "Tổng cơ năng = Động năng + Thế năng", "Total Mechanical Energy = KE + PE"),
            f(Subject.SCIENCE, 11, "Số Avogadro (N_A)", "Avogadro's Number", "1 mol chứa 6,022 × 10²³ hạt vi mô (nguyên tử / phân tử)", "1 mole contains 6.022 × 10²³ particles", "n = m / M = N / N_A", "n = m / M = N / N_A"),
            f(Subject.LOGIC, 6, "Định lý Chuồng Bồ Câu", "Pigeonhole Principle", "Nếu nhốt n+1 chim bồ câu vào n chuồng thì có ít nhất 1 chuồng chứa ≥ 2 con", "Putting n+1 items into n boxes guarantees ≥ 2 items in one box", "Rất hữu ích trong tổ hợp", "Key combinatorics tool"),
            f(Subject.LOGIC, 10, "Cấu trúc Stack vs Queue", "Stack vs Queue", "Stack: LIFO (Vào sau ra trước) | Queue: FIFO (Vào trước ra trước)", "Stack: LIFO (Last-In First-Out) | Queue: FIFO (First-In First-Out)", "Stack như chồng đĩa, Queue như xếp hàng", "Stack = plates, Queue = line")
        )
    }

    fun defaultStudyTasks(): List<StudyTaskEntity> = listOf(
        StudyTaskEntity(
            titleVi = "Ôn Hằng đẳng thức đáng nhớ & làm 5 câu Toán",
            titleEn = "Review Algebraic Identities & solve 5 Math problems",
            subjectCode = Subject.MATH.code,
            scheduledTime = "19:30",
            durationMinutes = 25,
            isCompleted = false
        ),
        StudyTaskEntity(
            titleVi = "Lật 5 thẻ Flashcard từ vựng Tiếng Anh",
            titleEn = "Review 5 English Vocabulary Flashcards",
            subjectCode = Subject.ENGLISH.code,
            scheduledTime = "20:15",
            durationMinutes = 15,
            isCompleted = false
        ),
        StudyTaskEntity(
            titleVi = "Thử thách Mini-game Tính nhẩm siêu tốc",
            titleEn = "Play a round of Math Blitz Mini-game",
            subjectCode = Subject.LOGIC.code,
            scheduledTime = "20:45",
            durationMinutes = 10,
            isCompleted = false
        )
    )

    fun defaultQuests(): List<QuestProgressEntity> = listOf(
        QuestProgressEntity(
            id = "daily_quiz_5",
            typeCode = QuestType.DAILY.code,
            titleVi = "Trả lời đúng 5 câu hỏi bất kỳ",
            titleEn = "Answer 5 questions correctly",
            targetCount = 5,
            currentCount = 0,
            rewardXp = 50,
            rewardCoins = 30
        ),
        QuestProgressEntity(
            id = "daily_flash_5",
            typeCode = QuestType.DAILY.code,
            titleVi = "Ôn tập 5 thẻ Flashcard ngắt quãng",
            titleEn = "Review 5 spaced-repetition flashcards",
            targetCount = 5,
            currentCount = 0,
            rewardXp = 40,
            rewardCoins = 25
        ),
        QuestProgressEntity(
            id = "daily_minigame_1",
            typeCode = QuestType.DAILY.code,
            titleVi = "Hoàn thành 1 ván Mini-game giáo dục",
            titleEn = "Complete 1 educational mini-game",
            targetCount = 1,
            currentCount = 0,
            rewardXp = 35,
            rewardCoins = 25
        ),
        QuestProgressEntity(
            id = "weekly_exam_2",
            typeCode = QuestType.WEEKLY.code,
            titleVi = "Hoàn thành 2 bài Thi thử bấm giờ",
            titleEn = "Complete 2 timed mock exams",
            targetCount = 2,
            currentCount = 0,
            rewardXp = 150,
            rewardCoins = 100
        ),
        QuestProgressEntity(
            id = "weekly_mistake_3",
            typeCode = QuestType.WEEKLY.code,
            titleVi = "Vá 3 lỗi sai trong Sổ tay lỗi sai",
            titleEn = "Resolve 3 items in Mistake Notebook",
            targetCount = 3,
            currentCount = 0,
            rewardXp = 120,
            rewardCoins = 80
        )
    )

    fun defaultBadges(): List<BadgeEntity> = listOf(
        BadgeEntity(
            code = "FIRST_STEP",
            titleVi = "Khởi đầu rực rỡ",
            titleEn = "First Spark",
            descVi = "Bắt đầu hành trình học tập trên BrainPlay",
            descEn = "Begin your learning adventure on BrainPlay",
            isUnlocked = true,
            unlockedAt = System.currentTimeMillis()
        ),
        BadgeEntity(
            code = "STREAK_MASTER",
            titleVi = "Ngọn lửa bền bỉ",
            titleEn = "Streak Keeper",
            descVi = "Đạt cấp độ 3 trở lên qua luyện tập đều đặn",
            descEn = "Reach Level 3 through consistent study",
            isUnlocked = false
        ),
        BadgeEntity(
            code = "MISTAKE_SLAYER",
            titleVi = "Thợ săn lỗ hổng",
            titleEn = "Gap Patcher",
            descVi = "Ôn tập và vá thành công lỗi sai trong Sổ tay",
            descEn = "Resolve mistakes via spaced repetition",
            isUnlocked = false
        ),
        BadgeEntity(
            code = "SPEED_GENIUS",
            titleVi = "Tia chớp tính nhẩm",
            titleEn = "Speed Thinker",
            descVi = "Đạt ít nhất 60 điểm trong Mini-game",
            descEn = "Score 60+ points in an educational mini-game",
            isUnlocked = false
        ),
        BadgeEntity(
            code = "PET_GUARDIAN",
            titleVi = "Bạn thân thú cưng",
            titleEn = "Pet Guardian",
            descVi = "Chăm sóc thú cưng đạt độ vui vẻ 95%+",
            descEn = "Care for your virtual pet to 95%+ happiness",
            isUnlocked = false
        ),
        BadgeEntity(
            code = "BOSS_HUNTER",
            titleVi = "Dũng sĩ diệt Boss",
            titleEn = "Boss Slayer",
            descVi = "Chiến thắng trận Săn Boss cuối tuần",
            descEn = "Defeat the Weekly Mistake Boss in Battle",
            isUnlocked = false
        ),
        BadgeEntity(
            code = "CARD_CREATOR",
            titleVi = "Kiến trúc sư ghi nhớ",
            titleEn = "Memory Architect",
            descVi = "Tự tạo thẻ Flashcard học tập đầu tiên",
            descEn = "Create your first custom spaced-repetition flashcard",
            isUnlocked = false
        )
    )

    fun defaultFormulaReferences(): List<FormulaReferenceItem> = listOf(
        FormulaReferenceItem(
            subject = Subject.MATH,
            titleVi = "7 Hằng đẳng thức cốt lõi",
            titleEn = "Core Algebraic Identities",
            formula = "(a ± b)² = a² ± 2ab + b²  |  a² - b² = (a - b)(a + b)",
            noteVi = "Dùng thường xuyên trong rút gọn biểu thức & giải phương trình.",
            noteEn = "Essential for factoring polynomials and simplifying expressions."
        ),
        FormulaReferenceItem(
            subject = Subject.MATH,
            titleVi = "Phương trình bậc 2 & Vi-ét",
            titleEn = "Quadratic & Vieta's Formulas",
            formula = "Δ = b² - 4ac  |  x₁ + x₂ = -b/a  |  x₁·x₂ = c/a",
            noteVi = "Δ > 0 có 2 nghiệm phân biệt; Δ = 0 có nghiệm kép.",
            noteEn = "Δ > 0 gives 2 distinct real roots; Δ = 0 gives 1 repeated root."
        ),
        FormulaReferenceItem(
            subject = Subject.MATH,
            titleVi = "Định lý Pythagore & Lượng giác",
            titleEn = "Pythagoras & Trigonometry",
            formula = "c² = a² + b²  |  sin²α + cos²α = 1",
            noteVi = "Áp dụng cho tam giác vuông và hệ thức lượng giác.",
            noteEn = "Fundamental right-triangle and unit-circle identity."
        ),
        FormulaReferenceItem(
            subject = Subject.ENGLISH,
            titleVi = "Hiện tại hoàn thành (Present Perfect)",
            titleEn = "Present Perfect Tense",
            formula = "S + have/has + V3/ed (+ since / for)",
            noteVi = "Diễn tả hành động bắt đầu ở quá khứ, kéo dài đến hiện tại.",
            noteEn = "Actions started in the past continuing to or relevant in the present."
        ),
        FormulaReferenceItem(
            subject = Subject.ENGLISH,
            titleVi = "Câu điều kiện loại 1, 2, 3",
            titleEn = "Conditionals (1st, 2nd, 3rd)",
            formula = "1: If + V1, will + V0  |  2: If + V2, would + V0",
            noteVi = "Loại 2 giả định trái với hiện tại; loại 3 trái với quá khứ.",
            noteEn = "Type 2 = unreal present; Type 3 = unreal past (had + V3 / would have)."
        ),
        FormulaReferenceItem(
            subject = Subject.SCIENCE,
            titleVi = "Định luật Ôm & Công suất điện",
            titleEn = "Ohm's Law & Electric Power",
            formula = "I = U / R  |  P = U · I = I²R",
            noteVi = "Đơn vị: U (Volt), I (Ampe), R (Ohm), P (Watt).",
            noteEn = "Units: V (Volts), I (Amps), R (Ohms), P (Watts)."
        ),
        FormulaReferenceItem(
            subject = Subject.SCIENCE,
            titleVi = "Động lực học & Áp suất",
            titleEn = "Newton's 2nd Law & Pressure",
            formula = "F = m · a  |  p = F / S  |  Wđ = ½mv²",
            noteVi = "Lực (N), Áp suất (Pa = N/m²), Năng lượng (Joule).",
            noteEn = "Force (N), Pressure (Pa = N/m²), Kinetic Energy (J)."
        ),
        FormulaReferenceItem(
            subject = Subject.LOGIC,
            titleVi = "Tổ hợp & Phủ định Logic",
            titleEn = "Combinations & Logical Negation",
            formula = "C(n, 2) = n(n - 1)/2  |  ¬(∀x P(x)) ⇔ ∃x ¬P(x)",
            noteVi = "Phủ định của 'mọi' là 'tồn tại ít nhất một' phản ví dụ.",
            noteEn = "Negating 'for all' produces 'there exists at least one' counterexample."
        ),
        FormulaReferenceItem(
            subject = Subject.MATH,
            titleVi = "Chu vi & Diện tích Hình học cơ bản",
            titleEn = "Core Geometry Area & Perimeter",
            formula = "S_tam_giác = ½a·h  |  S_tròn = πR²  |  S_thang = ½(a+b)·h",
            noteVi = "Ghi nhớ π ≈ 3,14 cho bài toán hình tròn lớp 5–9.",
            noteEn = "Use π ≈ 3.14 for circle area and circumference."
        ),
        FormulaReferenceItem(
            subject = Subject.MATH,
            titleVi = "Logarit & Đạo hàm nâng cao",
            titleEn = "Logarithms & Calculus Rules",
            formula = "logₐ(x·y) = logₐx + logₐy  |  (eˣ)' = eˣ  |  (ln x)' = 1/x",
            noteVi = "Công thức nền tảng cho chương trình Toán THPT lớp 11–12.",
            noteEn = "Essential Grade 11–12 calculus and exponential rules."
        ),
        FormulaReferenceItem(
            subject = Subject.ENGLISH,
            titleVi = "Câu bị động & Câu tường thuật",
            titleEn = "Passive Voice & Reported Speech",
            formula = "Passive: S + be + V3  |  Reported: backshift tense + time words",
            noteVi = "Đổi now → then, today → that day, yesterday → the day before.",
            noteEn = "Shift now → then, today → that day, yesterday → the day before."
        ),
        FormulaReferenceItem(
            subject = Subject.SCIENCE,
            titleVi = "Nhiệt học & Nhiệt lượng",
            titleEn = "Thermal Energy & Heat",
            formula = "Q = m · c · Δt  |  0°C = 273 K",
            noteVi = "m: khối lượng (kg), c: nhiệt dung riêng (J/kg.K), Δt: độ tăng nhiệt độ.",
            noteEn = "m: mass (kg), c: specific heat capacity, Δt: temperature change."
        ),
        FormulaReferenceItem(
            subject = Subject.LOGIC,
            titleVi = "Độ phức tạp Thuật toán (Big-O)",
            titleEn = "Algorithm Time Complexity",
            formula = "O(1) < O(log N) < O(N) < O(N log N) < O(N²)",
            noteVi = "Binary Search đạt O(log N); MergeSort đạt O(N log N).",
            noteEn = "Binary Search runs in O(log N); MergeSort runs in O(N log N)."
        )
    )
}
