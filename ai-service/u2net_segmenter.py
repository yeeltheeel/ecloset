import os
import numpy as np
from PIL import Image
from rembg import remove, new_session


class U2NetSegmenter:
    """
    Сегментация одежды (удаление фона) с помощью U2Net через rembg.
    Возвращает RGBA-изображение с прозрачным фоном.
    """

    DEFAULT_MODEL = "u2net"

    def __init__(self, model_name: str | None = None):
        self.model_name = model_name or os.getenv(
            "SEGMENTATION_MODEL", self.DEFAULT_MODEL
        )

        print(f"Loading segmentation model: {self.model_name}")

        # Создаём сессию один раз, она переиспользуется
        self.session = new_session(self.model_name)

        print(f"{self.model_name} initialized successfully.")

    def segment(self, image: Image.Image) -> Image.Image:
        """
        Принимает PIL Image.
        Возвращает RGBA с прозрачным фоном.
        """
        # rembg сам разбирается с EXIF-ориентацией внутри,
        # но мы уже сделали transpose на уровне API — это ок.
        image_rgb = image.convert("RGB")

        # remove() возвращает PIL Image в RGBA
        result = remove(
            image_rgb,
            session=self.session,
            # Полезные параметры для улучшения краёв:
            alpha_matting=True,         # сглаживание краёв (волосы, ткань)
            alpha_matting_foreground_threshold=240,
            alpha_matting_background_threshold=10,
            alpha_matting_erode_size=10,
        )

        # На всякий случай убеждаемся, что размер совпадает
        if result.size != image_rgb.size:
            result = result.resize(
                image_rgb.size, Image.Resampling.LANCZOS
            )

        return result