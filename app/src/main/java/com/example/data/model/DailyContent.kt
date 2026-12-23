package com.example.data.model

import java.util.Calendar

data class FeelingOption(
    val label: String,
    val emoji: String
)

data class StoicQuote(
    val text: String,
    val author: String
)

data class DailyLesson(
    val dayNumber: Int = 1,
    val theme: String = "Curiosity",
    val title: String,
    val text: String,
    val thoughtQuestion: String,
    val journalPrompt: String,
    val stoicQuote: String = "You have power over your mind — not outside events. Realize this, and you will find strength.",
    val quoteAuthor: String = "Marcus Aurelius"
)

data class StoicismLesson(
    val title: String,
    val definition: String,
    val lessonTitle: String,
    val lessonBody: String,
    val inYourControl: List<String>,
    val notInYourControl: List<String>,
    val thoughtQuestion: String,
    val quotes: List<StoicQuote>
)

object DailyContent {
    val thirtyDayLessons: List<DailyLesson> = listOf(
        DailyLesson(1, "Curiosity", "Curiosity is a discipline.", "Ask one better question today than you did yesterday. Write it down. Chase it. Wisdom grows where curiosity is protected.", "What is one belief you hold that you have never questioned?", "What did you learn about yourself this week?", "You have power over your mind — not outside events. Realize this, and you will find strength.", "Marcus Aurelius"),
        DailyLesson(2, "Stoicism", "Guard your attention.", "What you repeatedly give attention to quietly shapes the person you become. Guard your morning before the world borrows it.", "Which noise steals your clarity first each day?", "What deserves your undivided attention tomorrow?", "We suffer more in imagination than in reality.", "Seneca"),
        DailyLesson(3, "Discipline", "Small faithfulness builds character.", "Great lives are rarely built in dramatic leaps. They are shaped in ordinary hours kept faithfully when nobody is watching.", "Which small promise to yourself keeps slipping?", "Describe one quiet discipline you will honor for seven days.", "No person is free who is not master of himself.", "Epictetus"),
        DailyLesson(4, "Gratitude", "Notice what is already here.", "Gratitude is not ignoring hardship; it is refusing to let what is missing blind you to what sustains you right now.", "What ordinary comfort did you overlook this morning?", "List three quiet blessings you rarely thank anyone for.", "He is a wise man who does not grieve for the things which he has not, but rejoices for those which he has.", "Epictetus"),
        DailyLesson(5, "African Thought", "Remember whose shoulders hold you.", "Knowledge grows deeper when you remember the stories, languages, and perseverance of those who walked before you.", "Whose wisdom from your family or heritage still guides you?", "Write about a lesson passed down by an elder.", "Until the lion learns how to write, every story will glorify the hunter.", "African Proverb"),
        DailyLesson(6, "Wisdom", "Pause before you answer.", "Quick speech often protects pride, while a slow answer protects truth. Leave room for silence between hearing and replying.", "When did a hasty reaction cost you peace?", "Recall a moment where silence made you wiser.", "Nature hath given men one tongue but two ears, that we may hear from others twice as much as we speak.", "Epictetus"),
        DailyLesson(7, "Character", "Who you are when unobserved.", "Reputation is what crowds see; character is what remains when the room is empty and shortcuts are easy.", "Where are you tempted to choose convenience over principle?", "What standard do you refuse to lower?", "Waste no more time arguing about what a good man should be. Be one.", "Marcus Aurelius"),
        DailyLesson(8, "Time", "Treat hours as borrowed gold.", "You guard your money carefully, yet spend hours carelessly. Every morning hands you twenty-four unrepeatable hours.", "Where did two hours vanish yesterday without fruit?", "How would you spend today if you truly prized your time?", "It is not that we have a short time to live, but that we waste a lot of it.", "Seneca"),
        DailyLesson(9, "Control", "Separate effort from outcome.", "Give your fullest focus to preparation, honesty, and care. Release the final verdict once your honest effort is spent.", "What outcome are you trying too hard to force?", "Write down what belongs to your effort versus what belongs to chance.", "Some things are in our control and others not.", "Epictetus"),
        DailyLesson(10, "Courage", "Do the right thing quietly.", "Courage rarely announces itself loudly. Sometimes it is simply speaking gently when anger is easier, or beginning before you feel ready.", "What honest step have you delayed out of fear?", "Where can you show calm courage today?", "Luck is what happens when preparation meets opportunity.", "Seneca"),
        DailyLesson(11, "Curiosity", "Read voices that challenge you.", "A library is a room full of mentors across centuries. Seek books that sharpen your thinking rather than only echo it.", "What topic intimidates you enough to explore it?", "Which book changed how you view the world?", "Acquire the habit of reading deeply rather than scrolling widely.", "Inner Room Principle"),
        DailyLesson(12, "Stoicism", "Expect friction without resentment.", "Delays, misunderstandings, and tired days are part of human life. Meet them as practice for patience instead of interruptions.", "Which annoyance tested your patience most recently?", "How can you greet tomorrow's obstacles calmly?", "The impediment to action advances action. What stands in the way becomes the way.", "Marcus Aurelius"),
        DailyLesson(13, "Discipline", "Rest is part of endurance.", "A sharp mind grows dull without stillness and sleep. Resting deliberately prepares you to think clearly tomorrow.", "Are you truly resting, or merely distracting yourself?", "Design one quiet evening hour without screens.", "Nothing is so necessary as quietness of spirit.", "Seneca"),
        DailyLesson(14, "Gratitude", "Thank someone before it is late.", "Unspoken gratitude helps no one. A short sincere message today warms two hearts more than polished praise later.", "Who quietly encouraged you during a hard season?", "Write the note of thanks you have been postponing.", "Gratitude turns what we have into enough.", "Proverb"),
        DailyLesson(15, "African Thought", "Community without losing self.", "Ubuntu teaches that dignity grows in relationship. We become more deeply ourselves when we honor the humanity of others.", "How can you strengthen someone else's dignity today?", "Reflect on a moment when community carried you forward.", "I am because we are.", "Ubuntu Philosophy"),
        DailyLesson(16, "Wisdom", "Name your assumptions.", "Most confusion hides inside an unexamined assumption. Write the belief on paper and test whether it is true or merely familiar.", "What assumption about yourself might be outdated?", "Question one rigid 'always' or 'never' in your thoughts.", "It is impossible for a man to learn what he thinks he already knows.", "Epictetus"),
        DailyLesson(17, "Character", "Keep speech free of venom.", "Bitterness hurts the vessel carrying it long before it touches anyone else. Refuse gossip and speak only what builds clarity.", "When was the last time you walked away from unkind talk?", "How does speech shape the peace inside your own house?", "The best revenge is to be unlike him who performed the injury.", "Marcus Aurelius"),
        DailyLesson(18, "Time", "Begin before perfect conditions.", "Waiting for ideal mood or perfect tools keeps noble ideas trapped on paper. Ten honest minutes today beat ten grand plans next year.", "What meaningful work awaits a humble first draft?", "Commit to fifteen quiet minutes on one unfinished task.", "Begin at once to live, and count each separate day as a separate life.", "Seneca"),
        DailyLesson(19, "Control", "Protect the inner door.", "Other people's moods are weather passing outside. You decide whether to leave the door wide open or keep your room serene.", "Whose impatience do you absorb too easily?", "What boundary protects your calm without bitterness?", "If you are pained by any external thing, it is not this thing that disturbs you, but your own judgment about it.", "Marcus Aurelius"),
        DailyLesson(20, "Courage", "Admit when you are wrong.", "Changing your mind in the light of truth is not weakness — it is proof that you love truth more than ego.", "What mistake taught you something priceless?", "Where do you owe someone — or yourself — an honest apology?", "If someone is able to show me that what I think or do is not right, I will happily change.", "Marcus Aurelius"),
        DailyLesson(21, "Curiosity", "Carry a notebook of questions.", "Answers expire quickly; great questions stay alive for decades. Collect questions the way others collect possessions.", "What three questions have stayed on your mind this month?", "Choose one question to study slowly this week.", "The heart of the discerning acquires knowledge, and the ear of the wise seeks it out.", "Proverbs 18:15"),
        DailyLesson(22, "Stoicism", "Practice simple contentment.", "Peace lowers when appetite grows endless. Enjoy simple meals, clean light, quiet conversation, and enough for today.", "What unnecessary want is robbing you of joy?", "Notice one simple pleasure today without rushing past it.", "Wealth consists not in having great possessions, but in having few wants.", "Epictetus"),
        DailyLesson(23, "Discipline", "Finish what you open.", "Scattered starts drain self-respect. Closing one small task cleanly restores quiet confidence for the next.", "Which open loop weighs heaviest on your mind?", "Pick one small duty to finish before sunset.", "How much more grievous are the consequences of anger than the causes of it.", "Marcus Aurelius"),
        DailyLesson(24, "Gratitude", "Remember past prayers answered.", "Memory grows forgetful under pressure. Looking back at difficulties you survived steadies your heart for what sits ahead.", "What storm from last year barely crosses your mind now?", "Write a short paragraph honoring how far you have come.", "True happiness is to enjoy the present without anxious dependence upon the future.", "Seneca"),
        DailyLesson(25, "African Thought", "Guard your language and thought.", "The words you think in shape what you notice and dream. Feed your inner vocabulary with beauty, precision, and dignity.", "What phrase or proverb keeps you grounded?", "Write down a saying from your culture and explain why it matters.", "Wisdom is like a baobab tree; no one individual can embrace it.", "Akan Proverb"),
        DailyLesson(26, "Wisdom", "Learn from ordinary people.", "Every person carries knowledge earned in battles you have never seen. Listen with genuine curiosity rather than hurry.", "What could you learn from someone much older or younger than you?", "Recall a surprising insight from an everyday conversation.", "When you arise in the morning think of what a privilege it is to be alive, to think, to enjoy, to love.", "Marcus Aurelius"),
        DailyLesson(27, "Character", "Prefer steady honesty.", "Small exaggerations blur trust with yourself. Speak plainly, promise modestly, and let reliability become your signature.", "Where did you overpromise recently out of eagerness?", "Describe what quiet trustworthiness looks like this week.", "First say to yourself what you would be; and then do what you have to do.", "Epictetus"),
        DailyLesson(28, "Time", "Live this chapter fully.", "Stop treating today merely as a hallway to a better future. The life you are preparing for is unfolding quietly right now.", "What present gift are you postponing until life slows down?", "How will you be fully present in one hour today?", "Hang on to your youthful enthusiasms — you will be able to use them better when you are older.", "Seneca"),
        DailyLesson(29, "Control", "Respond with deliberate grace.", "Between stimulus and response lives a quiet breath. That single breath holds your freedom, your wisdom, and your peace.", "When will you pause for three seconds before answering today?", "Reflect on a recent moment where poise won the day.", "You could leave life right now. Let that determine what you do and say and think.", "Marcus Aurelius"),
        DailyLesson(30, "Courage", "Keep walking steadily.", "Growth is invisible day to day, yet unmistakable season to season. Do not despise quiet beginnings or unhurried progress.", "What quiet growth in you deserves recognition today?", "Write one encouraging line for the next thirty days.", "No great thing is created suddenly.", "Epictetus")
    )

    fun lessonForToday(): DailyLesson {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val index = ((dayOfYear - 1) % thirtyDayLessons.size).coerceIn(0, thirtyDayLessons.lastIndex)
        return thirtyDayLessons[index]
    }

    val lesson: DailyLesson
        get() = lessonForToday()

    val stoicism = StoicismLesson(
        title = "Stoicism — The Philosophy of Inner Freedom",
        definition = "Stoicism is the art of focusing only on what you can control, and letting go of the rest.",
        lessonTitle = "The Dichotomy of Control",
        lessonBody = "There are things in your control: your thoughts, your response, your effort. And things not in your control: other people's opinions, the past, the outcome. Peace comes when you stop fighting for control over the second list.",
        inYourControl = listOf(
            "Your thoughts",
            "Your response",
            "Your effort"
        ),
        notInYourControl = listOf(
            "Other people's opinions",
            "The past",
            "The outcome"
        ),
        thoughtQuestion = "What are you trying to control today that is not yours to control?",
        quotes = listOf(
            StoicQuote(
                text = "You have power over your mind — not outside events. Realize this, and you will find strength.",
                author = "Marcus Aurelius"
            ),
            StoicQuote(
                text = "We suffer more in imagination than in reality.",
                author = "Seneca"
            ),
            StoicQuote(
                text = "No person is free who is not master of himself.",
                author = "Epictetus"
            )
        )
    )

    val feelingOptions: List<FeelingOption> = listOf(
        FeelingOption(label = "Calm", emoji = "😌"),
        FeelingOption(label = "Grateful", emoji = "🙏"),
        FeelingOption(label = "Hopeful", emoji = "🌱"),
        FeelingOption(label = "Tired", emoji = "🫥"),
        FeelingOption(label = "Anxious", emoji = "🌧️"),
        FeelingOption(label = "Joyful", emoji = "☀️"),
        FeelingOption(label = "Focused", emoji = "🎯")
    )

    val journalPrompts: List<String> = listOf(
        "What did you learn about yourself this week?",
        "What is one belief you hold that you have never questioned?",
        "What are you trying to control today that is not yours to control?",
        "Which quiet habit gave you the most clarity this month?",
        "What truth are you avoiding out of comfort?",
        "Write one sentence to your future self six months from now."
    )

    val sharedThemes: List<String> = listOf(
        "Curiosity",
        "Stoicism",
        "Gratitude",
        "African Thought",
        "Stillness"
    )

    const val DEFAULT_COMMUNITY_PRINCIPLES =
        "Quiet thoughts only. No likes, no followers, no rankings, no selfies, no links, no spam, no insults. Speak slowly, think deeply, and leave the room calmer than you found it."
}
