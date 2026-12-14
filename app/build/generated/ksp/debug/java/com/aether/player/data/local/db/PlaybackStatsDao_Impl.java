package com.aether.player.data.local.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.aether.player.data.local.db.entities.SongStatsEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PlaybackStatsDao_Impl implements PlaybackStatsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SongStatsEntity> __insertionAdapterOfSongStatsEntity;

  public PlaybackStatsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSongStatsEntity = new EntityInsertionAdapter<SongStatsEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `song_stats` (`songUri`,`playCount`,`lastPlayed`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SongStatsEntity entity) {
        statement.bindString(1, entity.getSongUri());
        statement.bindLong(2, entity.getPlayCount());
        statement.bindLong(3, entity.getLastPlayed());
      }
    };
  }

  @Override
  public Object insertOrUpdate(final SongStatsEntity stats,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSongStatsEntity.insert(stats);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getStats(final String songUri,
      final Continuation<? super SongStatsEntity> $completion) {
    final String _sql = "SELECT * FROM song_stats WHERE songUri = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, songUri);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SongStatsEntity>() {
      @Override
      @Nullable
      public SongStatsEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSongUri = CursorUtil.getColumnIndexOrThrow(_cursor, "songUri");
          final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "playCount");
          final int _cursorIndexOfLastPlayed = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayed");
          final SongStatsEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpSongUri;
            _tmpSongUri = _cursor.getString(_cursorIndexOfSongUri);
            final int _tmpPlayCount;
            _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
            final long _tmpLastPlayed;
            _tmpLastPlayed = _cursor.getLong(_cursorIndexOfLastPlayed);
            _result = new SongStatsEntity(_tmpSongUri,_tmpPlayCount,_tmpLastPlayed);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SongStatsEntity>> getRecentlyPlayed(final int limit) {
    final String _sql = "SELECT * FROM song_stats ORDER BY lastPlayed DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"song_stats"}, new Callable<List<SongStatsEntity>>() {
      @Override
      @NonNull
      public List<SongStatsEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSongUri = CursorUtil.getColumnIndexOrThrow(_cursor, "songUri");
          final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "playCount");
          final int _cursorIndexOfLastPlayed = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayed");
          final List<SongStatsEntity> _result = new ArrayList<SongStatsEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SongStatsEntity _item;
            final String _tmpSongUri;
            _tmpSongUri = _cursor.getString(_cursorIndexOfSongUri);
            final int _tmpPlayCount;
            _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
            final long _tmpLastPlayed;
            _tmpLastPlayed = _cursor.getLong(_cursorIndexOfLastPlayed);
            _item = new SongStatsEntity(_tmpSongUri,_tmpPlayCount,_tmpLastPlayed);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<SongStatsEntity>> getMostPlayed(final int limit) {
    final String _sql = "SELECT * FROM song_stats ORDER BY playCount DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"song_stats"}, new Callable<List<SongStatsEntity>>() {
      @Override
      @NonNull
      public List<SongStatsEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSongUri = CursorUtil.getColumnIndexOrThrow(_cursor, "songUri");
          final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "playCount");
          final int _cursorIndexOfLastPlayed = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayed");
          final List<SongStatsEntity> _result = new ArrayList<SongStatsEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SongStatsEntity _item;
            final String _tmpSongUri;
            _tmpSongUri = _cursor.getString(_cursorIndexOfSongUri);
            final int _tmpPlayCount;
            _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
            final long _tmpLastPlayed;
            _tmpLastPlayed = _cursor.getLong(_cursorIndexOfLastPlayed);
            _item = new SongStatsEntity(_tmpSongUri,_tmpPlayCount,_tmpLastPlayed);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object logPlay(final String songUri, final Continuation<? super Unit> $completion) {
    return PlaybackStatsDao.DefaultImpls.logPlay(PlaybackStatsDao_Impl.this, songUri, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
