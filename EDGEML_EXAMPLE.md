# EdgeML Integration in FlorisBoard

This fork demonstrates EdgeML federated learning integration.

## What's Added

### Integration Code (47 lines)
- `app/src/main/kotlin/dev/patrickgold/florisboard/edgeml/EdgeMLClient.kt`
- `app/src/main/kotlin/dev/patrickgold/florisboard/edgeml/TrainingCollector.kt`
- `app/src/main/kotlin/dev/patrickgold/florisboard/edgeml/FederatedTrainer.kt`

### How to Complete the Integration

To make this work, you need to:

1. **Initialize EdgeMLClient** in `FlorisApplication.kt`:
   ```kotlin
   import dev.patrickgold.florisboard.edgeml.EdgeMLClient
   import dev.patrickgold.florisboard.edgeml.FederatedTrainer

   class FlorisApplication : Application() {
       override fun onCreate() {
           super.onCreate()

           // Initialize EdgeML
           EdgeMLClient.initialize(this, BuildConfig.EDGEML_API_KEY)
           FederatedTrainer.schedule(this)
       }
   }
   ```

2. **Hook TrainingCollector** into the text input flow:
   - Find where words are committed (likely in `SmartbarView.kt` or similar)
   - Add training collection:
   ```kotlin
   private val trainingCollector = TrainingCollector()

   fun onWordCommitted(word: String) {
       trainingCollector.onWordCommitted(wordHistory, word)
       // existing code...
   }
   ```

3. **Add API key** to `local.properties`:
   ```
   EDGEML_API_KEY=ek_live_your_key_here
   ```

## Build & Test

```bash
./gradlew assembleDebug
./gradlew installDebug
```

See `docs/EDGEML_INTEGRATION.md` for complete guide.
