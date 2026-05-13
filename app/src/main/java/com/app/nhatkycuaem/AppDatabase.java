package com.app.nhatkycuaem;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {DiaryEntry.class, User.class, Goal.class, FailureRecord.class, MemoryStar.class, EmotionTree.class, GoalSteps.class, BigFiveResult.class, QuizResult.class}, version = 9)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract DiaryDao diaryDao();
    public abstract UserDao userDao();
    public abstract GoalDao goalDao();
    public abstract FailureRecordDao failureRecordDao();
    public abstract MemoryStarDao memoryStarDao();
    public abstract EmotionTreeDao emotionTreeDao();
    public abstract GoalStepsDao goalStepsDao();
    public abstract BigFiveResultDao bigFiveResultDao();
    public abstract QuizResultDao quizResultDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "diary_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
