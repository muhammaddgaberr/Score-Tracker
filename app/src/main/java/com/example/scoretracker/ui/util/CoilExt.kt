package com.example.scoretracker.ui.util

import android.widget.ImageView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.scoretracker.R

/**
 * Loads a player photo or falls back to an initials avatar drawable.
 *
 * @param photoPath  Absolute file path saved in internal storage (nullable)
 * @param name       Player name — used to generate initials drawable as fallback
 * @param colorIndex Index into AvatarHelper.palette
 */
fun ImageView.loadPlayerPhoto(
    photoPath: String?,
    name: String,
    colorIndex: Int
) {
    if (photoPath != null) {
        load(photoPath) {
            transformations(CircleCropTransformation())
            placeholder(AvatarHelper.InitialsDrawable(
                initials   = name.take(2).uppercase(),
                bgColor    = AvatarHelper.getColor(colorIndex).bg,
                textColor  = AvatarHelper.getColor(colorIndex).text
            ))
            error(AvatarHelper.InitialsDrawable(
                initials   = name.take(2).uppercase(),
                bgColor    = AvatarHelper.getColor(colorIndex).bg,
                textColor  = AvatarHelper.getColor(colorIndex).text
            ))
        }
    } else {
        AvatarHelper.setInitialsAvatar(this, name, colorIndex)
    }
}

/**
 * Same as above but without circle crop — used for the dialog preview
 * where the ImageView itself is already circular via shapeAppearance.
 */
fun ImageView.loadPlayerPhotoSquare(
    photoPath: String?,
    name: String,
    colorIndex: Int
) {
    if (photoPath != null) {
        load(photoPath) {
            placeholder(AvatarHelper.InitialsDrawable(
                initials   = name.take(2).uppercase(),
                bgColor    = AvatarHelper.getColor(colorIndex).bg,
                textColor  = AvatarHelper.getColor(colorIndex).text
            ))
        }
    } else {
        AvatarHelper.setInitialsAvatar(this, name, colorIndex)
    }
}
