package com.example.data.model

data class LibraryBook(
    val id: String,
    val title: String,
    val author: String,
    val topic: String,
    val type: String,
    val url: String,
    val description: String
)

object LibraryCatalog {
    val topics: List<String> = listOf(
        "All Topics",
        "Philosophy",
        "African Thought",
        "Psychology",
        "History",
        "Science",
        "Literature",
        "Economics",
        "Stoicism"
    )

    val books: List<LibraryBook> = listOf(
        LibraryBook(
            id = "meditations",
            title = "Meditations",
            author = "Marcus Aurelius",
            topic = "Philosophy",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/2680/pg2680.pdf",
            description = "Stoic reflections on discipline, death and duty."
        ),
        LibraryBook(
            id = "republic",
            title = "The Republic",
            author = "Plato",
            topic = "Philosophy",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/1497/pg1497.pdf",
            description = "Justice, the ideal city, and the philosopher-king."
        ),
        LibraryBook(
            id = "beyond_good_and_evil",
            title = "Beyond Good and Evil",
            author = "Nietzsche",
            topic = "Philosophy",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/4363/pg4363.pdf",
            description = "Morality, power and truth."
        ),
        LibraryBook(
            id = "souls_of_black_folk",
            title = "The Souls of Black Folk",
            author = "W.E.B. Du Bois",
            topic = "African Thought",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/408/pg408.pdf",
            description = "Double consciousness and Black identity."
        ),
        LibraryBook(
            id = "up_from_slavery",
            title = "Up From Slavery",
            author = "Booker T. Washington",
            topic = "African Thought",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/2376/pg2376.pdf",
            description = "From slavery to education and dignity."
        ),
        LibraryBook(
            id = "things_fall_apart",
            title = "Things Fall Apart",
            author = "Chinua Achebe",
            topic = "African Thought",
            type = "Borrow on Open Library",
            url = "https://openlibrary.org/works/OL362936W/Things_Fall_Apart",
            description = "Okonkwo and the clash of Igbo tradition and colonialism."
        ),
        LibraryBook(
            id = "decolonising_the_mind",
            title = "Decolonising the Mind",
            author = "Ngũgĩ wa Thiong'o",
            topic = "African Thought",
            type = "Borrow on Open Library",
            url = "https://openlibrary.org/works/OL2626707W/Decolonising_the_mind",
            description = "Language, power and African literature."
        ),
        LibraryBook(
            id = "interpretation_of_dreams",
            title = "The Interpretation of Dreams",
            author = "Sigmund Freud",
            topic = "Psychology",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/66048/pg66048.pdf",
            description = "Dreams, the unconscious and meaning."
        ),
        LibraryBook(
            id = "psychology_of_money",
            title = "The Psychology of Money",
            author = "Morgan Housel",
            topic = "Economics",
            type = "Borrow / Buy",
            url = "https://openlibrary.org/works/OL21674975W/The_psychology_of_money",
            description = "Behaviour beats intelligence in money."
        ),
        LibraryBook(
            id = "art_of_war",
            title = "The Art of War",
            author = "Sun Tzu",
            topic = "History",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/132/pg132.pdf",
            description = "Strategy, timing and knowing yourself and the enemy."
        ),
        LibraryBook(
            id = "the_prince",
            title = "The Prince",
            author = "Machiavelli",
            topic = "History",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/1232/pg1232.pdf",
            description = "Power, leadership and realism."
        ),
        LibraryBook(
            id = "origin_of_species",
            title = "On the Origin of Species",
            author = "Charles Darwin",
            topic = "Science",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/1228/pg1228.pdf",
            description = "Natural selection, variation and the quiet patience of life."
        ),
        LibraryBook(
            id = "enchiridion",
            title = "The Enchiridion",
            author = "Epictetus",
            topic = "Stoicism",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/45109/pg45109.pdf",
            description = "A concise handbook on inner freedom and mastering desire."
        ),
        LibraryBook(
            id = "seneca_morals",
            title = "Morals of a Happy Life",
            author = "Seneca",
            topic = "Stoicism",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/56075/pg56075.pdf",
            description = "Calm letters on time, adversity, anger, and self-command."
        ),
        LibraryBook(
            id = "crime_and_punishment",
            title = "Crime and Punishment",
            author = "Fyodor Dostoevsky",
            topic = "Literature",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/2554/pg2554.pdf",
            description = "Conscience, guilt, redemption and the inner life of a thinker."
        ),
        LibraryBook(
            id = "walden",
            title = "Walden",
            author = "Henry David Thoreau",
            topic = "Literature",
            type = "Free PDF",
            url = "https://www.gutenberg.org/cache/epub/205/pg205.pdf",
            description = "Deliberate living, solitude and simplifying the noisy world."
        )
    )
}
