package com.aether.player.data.local.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.aether.player.data.local.db.entities.SongMetadataOverrideEntity;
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
public final class SongMetadataDao_Impl implements SongMetadataDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SongMetadataOverrideEntity> __insertionAdapterOfSongMetadataOverrideEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOverride;

  public SongMetadataDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSongMetadataOverrideEntity = new EntityInsertionAdapter<SongMetadataOverrideEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `song_metadata_overrides` (`songUri`,`title`,`artist`,`album`,`genre`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SongMetadataOverrideEntity entity) {
        statement.bindString(1, entity.getSongUri());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getArtist());
        statement.bindString(4, entity.getAlbum());
        statement.bindString(5, entity.getGenre());
      }
    };
    this.__preparedStmtOfDeleteOverride = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM song_metadata_overrides WHERE songUri = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertOrUpdateOverride(final SongMetadataOverrideEntity override,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSongMetadataOverrideEntity.insert(override);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteOverride(final String songUri, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOverride.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, songUri);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteOverride.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SongMetadataOverrideEntity>> getAllOverrides() {
    final String _sql = "SELECT * FROM song_metadata_overrides";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"song_metadata_overrides"}, new Callable<List<SongMetadataOverrideEntity>>() {
      @Override
      @NonNull
      public List<SongMetadataOverrideEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSongUri = CursorUtil.getColumnIndexOrThrow(_cursor, "songUri");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "genre");
          final List<SongMetadataOverrideEntity> _result = new ArrayList<SongMetadataOverrideEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SongMetadataOverrideEntity _item;
            final String _tmpSongUri;
            _tmpSongUri = _cursor.getString(_cursorIndexOfSongUri);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final String _tmpAlbum;
            _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            final String _tmpGenre;
            _tmpGenre = _cursor.getString(_cursorIndexOfGenre);
            _item = new SongMetadataOverrideEntity(_tmpSongUri,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpGenre);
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
  public Object getAllOverridesSync(
      final Continuation<? super List<SongMetadataOverrideEntity>> $completion) {
    final String _sql = "SELECT * FROM song_metadata_overrides";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SongMetadataOverrideEntity>>() {
      @Override
      @NonNull
      public List<SongMetadataOverrideEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSongUri = CursorUtil.getColumnIndexOrThrow(_cursor, "songUri");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "genre");
          final List<SongMetadataOverrideEntity> _result = new ArrayList<SongMetadataOverrideEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SongMetadataOverrideEntity _item;
            final String _tmpSongUri;
            _tmpSongUri = _cursor.getString(_cursorIndexOfSongUri);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final String _tmpAlbum;
            _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            final String _tmpGenre;
            _tmpGenre = _cursor.getString(_cursorIndexOfGenre);
            _item = new SongMetadataOverrideEntity(_tmpSongUri,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpGenre);
            _result.add(_item);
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
  public Object getOverride(final String songUri,
      final Continuation<? super SongMetadataOverrideEntity> $completion) {
    final String _sql = "SELECT * FROM song_metadata_overrides WHERE songUri = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, songUri);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SongMetadataOverrideEntity>() {
      @Override
      @Nullable
      public SongMetadataOverrideEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSongUri = CursorUtil.getColumnIndexOrThrow(_cursor, "songUri");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "genre");
          final SongMetadataOverrideEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpSongUri;
            _tmpSongUri = _cursor.getString(_cursorIndexOfSongUri);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final String _tmpAlbum;
            _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            final String _tmpGenre;
            _tmpGenre = _cursor.getString(_cursorIndexOfGenre);
            _result = new SongMetadataOverrideEntity(_tmpSongUri,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpGenre);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
