package strategy.locking;

public interface LockProvider {
    boolean tryLock(String key, String userId, long ttl);
    void unlock(String key);
    boolean isLockExpired(String key);
    boolean isLockedBy(String key, String userId);
}
