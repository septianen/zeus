INSERT INTO works (id, title, description, category, created_date, thumbnail_url, video_url)
VALUES
    ('00000000-0000-0000-0000-000000000001',
     'Mountain Study',
     'Digital oil painting study exploring dramatic mountain landscapes with dynamic light and shadow. Created in Procreate using custom brushes to simulate oil texture.',
     'PAINTING', '2025-08-12', NULL, NULL),

    ('00000000-0000-0000-0000-000000000002',
     'City at Dawn',
     'Acrylic-style digital painting of an urban skyline bathed in early morning light. Focused on atmospheric perspective and warm color gradients.',
     'PAINTING', '2025-03-20', NULL, NULL),

    ('00000000-0000-0000-0000-000000000003',
     'Portrait Study No. 7',
     'Character portrait study focusing on rim lighting and skin texture rendering. Completed in a single 4-hour session.',
     'PAINTING', '2024-11-05', NULL, NULL),

    ('00000000-0000-0000-0000-000000000004',
     'Drift',
     'Ambient electronic track with slow melodic arpeggios and layered pads. Produced in Ableton Live using mostly hardware synthesizers.',
     'SONG', '2025-06-01', NULL, NULL),

    ('00000000-0000-0000-0000-000000000005',
     'Ember',
     'Lo-fi hip-hop instrumental featuring warm vinyl crackle, jazzy chords, and a slow trap beat. Mastered for streaming.',
     'SONG', '2025-01-15', NULL, NULL),

    ('00000000-0000-0000-0000-000000000006',
     'Parallax',
     'A short animated music video pairing original electronic music with procedurally generated visuals. Rendered in real-time using Processing.',
     'MUSIC_VIDEO', '2024-09-22', NULL, 'https://example.com/parallax.mp4'),

    ('00000000-0000-0000-0000-000000000007',
     'Portosaber',
     'Multi-module Android portfolio app built with Jetpack Compose, Clean Architecture, and Material 3. Features a gallery view, real-time chat via Firebase, and a built-in media player.',
     'ANDROID_APP', '2026-01-10', NULL, NULL);

INSERT INTO work_screenshots (work_id, position, url)
VALUES
    ('00000000-0000-0000-0000-000000000007', 0, 'https://example.com/portosaber/home.png'),
    ('00000000-0000-0000-0000-000000000007', 1, 'https://example.com/portosaber/detail.png'),
    ('00000000-0000-0000-0000-000000000007', 2, 'https://example.com/portosaber/chat.png');
