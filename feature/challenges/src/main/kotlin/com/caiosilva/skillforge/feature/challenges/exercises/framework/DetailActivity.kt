package com.caiosilva.skillforge.feature.challenges.exercises.framework

import android.app.Activity

/**
 * Placeholder Activity used as the target for explicit Intents in the
 * cat0_intent_junior exercise. This class exists solely to provide a
 * concrete class reference for Intent(context, DetailActivity::class.java).
 *
 * In a real app, this would be a full Activity with a layout and lifecycle
 * handling. For the purposes of this exercise, an empty subclass is enough
 * to demonstrate how explicit Intents reference their target by class.
 */
class DetailActivity : Activity()
