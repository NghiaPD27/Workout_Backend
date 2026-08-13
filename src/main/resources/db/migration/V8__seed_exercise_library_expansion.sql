WITH seed (name, category, difficulty, equipment, default_sets, default_reps, default_duration_seconds, description) AS (
    VALUES
        ('Pike Push-up', 'UPPER', 'INTERMEDIATE', 'NONE', 3, 8, NULL, 'Shoulder-focused push-up variation for upper-body pressing strength.'),
        ('Close-grip Push-up', 'UPPER', 'INTERMEDIATE', 'NONE', 3, 8, NULL, 'Triceps and chest push-up variation with a narrower hand position.'),
        ('Resistance Band Row', 'UPPER', 'INTERMEDIATE', 'RESISTANCE_BAND', 3, 12, NULL, 'Horizontal pull for back, shoulders, and arm strength.'),
        ('Dumbbell Shoulder Press', 'UPPER', 'INTERMEDIATE', 'DUMBBELLS', 3, 10, NULL, 'Overhead press pattern for shoulders and triceps.'),
        ('Biceps Curl', 'UPPER', 'INTERMEDIATE', 'DUMBBELLS', 3, 12, NULL, 'Arm curl pattern for elbow flexor strength.'),
        ('Bench Dip', 'UPPER', 'INTERMEDIATE', 'BENCH', 3, 10, NULL, 'Bodyweight triceps exercise using a bench or stable chair.'),
        ('Pull-up', 'UPPER', 'ADVANCED', 'PULL_UP_BAR', 4, 6, NULL, 'Vertical pulling exercise for back and arm strength.'),
        ('Decline Push-up', 'UPPER', 'ADVANCED', 'BENCH', 4, 8, NULL, 'Feet-elevated push-up that increases upper-body pressing demand.'),
        ('Barbell Bent-over Row', 'UPPER', 'ADVANCED', 'BARBELL', 4, 8, NULL, 'Advanced horizontal pull for back, shoulders, and arms.'),
        ('Close-grip Bench Press', 'UPPER', 'ADVANCED', 'BARBELL', 4, 8, NULL, 'Advanced pressing variation emphasizing triceps and chest.'),
        ('Bottom-up Kettlebell Press', 'UPPER', 'ADVANCED', 'KETTLEBELL', 3, 6, NULL, 'Shoulder stability press using a bottom-up kettlebell position.'),
        ('Hand-release Push-up', 'UPPER', 'ADVANCED', 'NONE', 4, 8, NULL, 'Strict push-up variation that resets each rep from the floor.'),

        ('Side Plank', 'CORE', 'INTERMEDIATE', 'NONE', 3, NULL, 30, 'Lateral core stability hold for obliques and trunk control.'),
        ('Hollow Hold', 'CORE', 'INTERMEDIATE', 'NONE', 3, NULL, 25, 'Anterior core hold for trunk tension and body control.'),
        ('Bicycle Crunch', 'CORE', 'INTERMEDIATE', 'NONE', 3, 16, NULL, 'Rotational core exercise targeting abs and obliques.'),
        ('Reverse Crunch', 'CORE', 'INTERMEDIATE', 'NONE', 3, 12, NULL, 'Lower-ab focused crunch pattern with controlled hip lift.'),
        ('Plank Shoulder Tap', 'CORE', 'INTERMEDIATE', 'NONE', 3, 12, NULL, 'Anti-rotation plank variation with alternating shoulder taps.'),
        ('Hanging Knee Raise', 'CORE', 'ADVANCED', 'PULL_UP_BAR', 4, 8, NULL, 'Advanced core flexion movement performed from a hanging position.'),
        ('V-up', 'CORE', 'ADVANCED', 'NONE', 4, 10, NULL, 'Advanced bodyweight core exercise lifting arms and legs together.'),
        ('Dragon Flag Progression', 'CORE', 'ADVANCED', 'BENCH', 4, 5, NULL, 'High-tension advanced core progression for trunk control.'),
        ('Renegade Row', 'CORE', 'ADVANCED', 'DUMBBELLS', 4, 8, NULL, 'Plank row variation combining anti-rotation core work and pulling.'),
        ('Plank Jack', 'CORE', 'ADVANCED', 'NONE', 3, NULL, 35, 'Dynamic plank variation adding cardio and core stability demand.'),

        ('Goblet Squat', 'LOWER', 'INTERMEDIATE', 'DUMBBELL', 3, 10, NULL, 'Loaded squat variation for legs and hips.'),
        ('Walking Lunge', 'LOWER', 'INTERMEDIATE', 'NONE', 3, 10, NULL, 'Dynamic single-leg lower-body exercise.'),
        ('Romanian Deadlift', 'LOWER', 'INTERMEDIATE', 'DUMBBELLS', 3, 10, NULL, 'Hip hinge pattern emphasizing hamstrings and glutes.'),
        ('Step-up', 'LOWER', 'INTERMEDIATE', 'BOX', 3, 10, NULL, 'Single-leg step exercise using a stable raised surface.'),
        ('Split Squat', 'LOWER', 'INTERMEDIATE', 'NONE', 3, 10, NULL, 'Stationary single-leg squat variation.'),
        ('Back Squat', 'LOWER', 'ADVANCED', 'BARBELL', 4, 6, NULL, 'Advanced loaded squat pattern for lower-body strength.'),
        ('Bulgarian Split Squat', 'LOWER', 'ADVANCED', 'BENCH', 4, 8, NULL, 'Rear-foot-elevated single-leg squat variation.'),
        ('Jump Squat', 'LOWER', 'ADVANCED', 'NONE', 4, 8, NULL, 'Explosive squat variation for lower-body power.'),
        ('Single-leg Romanian Deadlift', 'LOWER', 'ADVANCED', 'DUMBBELL', 4, 8, NULL, 'Advanced single-leg hinge for balance, hamstrings, and glutes.'),
        ('Pistol Squat To Box', 'LOWER', 'ADVANCED', 'BOX', 4, 5, NULL, 'Assisted advanced single-leg squat variation.'),

        ('Farmer Carry', 'FULL_BODY', 'INTERMEDIATE', 'DUMBBELLS', 3, NULL, 40, 'Loaded carry for grip, trunk, and full-body strength.'),
        ('Kettlebell Swing', 'FULL_BODY', 'INTERMEDIATE', 'KETTLEBELL', 3, 15, NULL, 'Dynamic hip-hinge conditioning movement.'),
        ('Dumbbell Thruster', 'FULL_BODY', 'INTERMEDIATE', 'DUMBBELLS', 3, 10, NULL, 'Squat-to-press movement combining lower and upper body work.'),
        ('Bear Crawl', 'FULL_BODY', 'INTERMEDIATE', 'NONE', 3, NULL, 30, 'Full-body crawling drill for coordination and trunk stability.'),
        ('Clean and Press', 'FULL_BODY', 'ADVANCED', 'KETTLEBELL', 4, 6, NULL, 'Advanced full-body lift combining hip drive and overhead pressing.'),
        ('Burpee', 'FULL_BODY', 'ADVANCED', 'NONE', 4, 10, NULL, 'High-intensity full-body conditioning exercise.'),
        ('Barbell Thruster', 'FULL_BODY', 'ADVANCED', 'BARBELL', 4, 6, NULL, 'Advanced squat-to-press strength and conditioning movement.'),
        ('Battle Rope Waves', 'FULL_BODY', 'ADVANCED', 'BATTLE_ROPE', 4, NULL, 30, 'Full-body conditioning movement using alternating rope waves.'),

        ('High Knees', 'CARDIO', 'INTERMEDIATE', 'NONE', 3, NULL, 40, 'Moderate-to-high intensity running drill in place.'),
        ('Skater Hop', 'CARDIO', 'INTERMEDIATE', 'NONE', 3, NULL, 35, 'Lateral cardio drill for coordination and conditioning.'),
        ('Jump Rope', 'CARDIO', 'INTERMEDIATE', 'JUMP_ROPE', 3, NULL, 60, 'Rhythmic cardio interval using a jump rope.'),
        ('Squat Thrust', 'CARDIO', 'INTERMEDIATE', 'NONE', 3, 10, NULL, 'Burpee-style conditioning drill without the jump.'),
        ('Mountain Climber Sprint', 'CARDIO', 'ADVANCED', 'NONE', 4, NULL, 35, 'Fast mountain climber interval for conditioning.'),
        ('Tuck Jump', 'CARDIO', 'ADVANCED', 'NONE', 4, 8, NULL, 'Explosive jumping cardio drill.'),
        ('Lateral Bounds', 'CARDIO', 'ADVANCED', 'NONE', 4, NULL, 35, 'Explosive lateral jumping drill for conditioning.'),
        ('Burpee To Jump', 'CARDIO', 'ADVANCED', 'NONE', 4, 8, NULL, 'Advanced burpee variation with a vertical jump finish.'),

        ('Downward-facing Dog', 'MOBILITY', 'INTERMEDIATE', 'NONE', 2, NULL, 40, 'Yoga-based mobility position for shoulders, back, hips, and calves.'),
        ('Thoracic Rotation', 'MOBILITY', 'INTERMEDIATE', 'NONE', 2, 8, NULL, 'Upper-back rotation mobility drill.'),
        ('Shoulder CARs', 'MOBILITY', 'INTERMEDIATE', 'NONE', 2, 6, NULL, 'Controlled shoulder articular rotations for joint control.'),
        ('Deep Squat Hold', 'MOBILITY', 'INTERMEDIATE', 'NONE', 2, NULL, 45, 'Lower-body mobility hold for hips, ankles, and spine position.'),
        ('Cossack Squat Mobility', 'MOBILITY', 'ADVANCED', 'NONE', 3, 6, NULL, 'Advanced lateral squat mobility drill.'),
        ('Scorpion Stretch', 'MOBILITY', 'ADVANCED', 'NONE', 2, 8, NULL, 'Advanced rotational mobility drill for hips and spine.'),
        ('Jefferson Curl', 'MOBILITY', 'ADVANCED', 'LIGHT_WEIGHT', 3, 6, NULL, 'Advanced posterior-chain mobility drill using light controlled loading.'),
        ('Bridge Hold', 'MOBILITY', 'ADVANCED', 'NONE', 3, NULL, 20, 'Advanced shoulder, spine, and hip mobility hold.')
)
INSERT INTO exercises (name, category, difficulty, equipment, default_sets, default_reps, default_duration_seconds, description)
SELECT name, category, difficulty, equipment, default_sets, default_reps, default_duration_seconds, description
FROM seed
WHERE NOT EXISTS (
    SELECT 1
    FROM exercises existing
    WHERE LOWER(existing.name) = LOWER(seed.name)
);
