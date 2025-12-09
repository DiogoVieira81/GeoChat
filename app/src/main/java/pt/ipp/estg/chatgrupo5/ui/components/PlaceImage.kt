package pt.ipp.estg.chatgrupo5.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import pt.ipp.estg.chatgrupo5.R

@Composable
fun PlaceImage(
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    if (imageUrl.isNullOrEmpty()) {
        Image(
            painter = painterResource(id = R.drawable.placeholder),
            contentDescription = "Sem imagem",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Imagem do lugar",
            modifier = modifier,
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.placeholder),
//            placeholder = painterResource(R.drawable.loading)
        )
    }
}