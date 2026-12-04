package com.isvane;

import com.isvane.dto.DuckTransactionRequest;
import com.isvane.dto.DuckTransactionResponse;
import com.isvane.entity.StoreInventory;
import com.isvane.entity.UserInventory;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class DuckService {

    private static final long STORE_ID = 1L;

    @ConfigProperty(name = "ducks.number", defaultValue = "100")
    int ducksNum;

    @Transactional
    void onStart(@Observes StartupEvent ev) {
        if (StoreInventory.count() == 0) {
            StoreInventory store = new StoreInventory();
            store.id = STORE_ID;
            store.storeDucks = ducksNum;
            store.persist();
        }
    }

    private StoreInventory getLockedStore() {
        return StoreInventory.findById(
            STORE_ID,
            LockModeType.PESSIMISTIC_WRITE
        );
    }

    private UserInventory getLockedUser(String userId) {
        return UserInventory.<UserInventory>find("userId", userId)
            .withLock(LockModeType.PESSIMISTIC_WRITE)
            .firstResult();
    }

    @Transactional
    public DuckTransactionResponse buy(
        String userId,
        @Valid DuckTransactionRequest request
    ) {
        StoreInventory store = getLockedStore();

        if (store == null) {
            return DuckTransactionResponse.error(
                "Inventory is unavailable!",
                0,
                0
            );
        }

        UserInventory user = getLockedUser(userId);
        if (user == null) {
            user = new UserInventory();
            user.userId = userId;
            user.ducks = 0;
            user.persist();
        }

        int quantity = request.quantity();

        if (store.storeDucks < quantity) {
            return DuckTransactionResponse.error(
                "Not enough stock",
                user.ducks,
                store.storeDucks
            );
        }

        store.storeDucks -= quantity;
        user.ducks += quantity;

        return DuckTransactionResponse.ok(
            "Success buying " + quantity + " amount of duck! Happy Quacking!",
            user.ducks,
            store.storeDucks
        );
    }

    @Transactional
    public DuckTransactionResponse sell(
        String userId,
        @Valid DuckTransactionRequest request
    ) {
        StoreInventory store = getLockedStore();

        if (store == null) {
            return DuckTransactionResponse.error(
                "Inventory is unavailable!",
                0,
                0
            );
        }

        UserInventory user = getLockedUser(userId);

        int currUserDucks = user != null ? user.ducks : 0;
        int quantity = request.quantity();

        if (currUserDucks < quantity) {
            return DuckTransactionResponse.error(
                "Not enough ducks",
                currUserDucks,
                store.storeDucks
            );
        }

        store.storeDucks += quantity;
        user.ducks -= quantity;

        return DuckTransactionResponse.ok(
            "Success selling " +
                quantity +
                " amount of duck! don't worry, they are in good hands!",
            user.ducks,
            store.storeDucks
        );
    }

    public int getUserDucks(String userId) {
        UserInventory user = UserInventory.<UserInventory>find(
            "userId",
            userId
        ).firstResult();
        return user != null ? user.ducks : 0;
    }

    public int getStoreDucks() {
        StoreInventory store = StoreInventory.findById(STORE_ID);
        return store != null ? store.storeDucks : 0;
    }
}
