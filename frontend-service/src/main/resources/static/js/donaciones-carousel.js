/* Carrusel público independiente del mapa y de sus dependencias. */
(function () {
  'use strict';

  document.querySelectorAll('[data-donation-carousel]').forEach(function (carousel) {
    const track = carousel.querySelector('[data-carousel-track]');
    const slides = Array.from(track.querySelectorAll('[data-carousel-slide]'));
    const controls = carousel.querySelector('[data-carousel-controls]');
    const previous = carousel.querySelector('[data-carousel-previous]');
    const next = carousel.querySelector('[data-carousel-next]');
    const position = carousel.querySelector('[data-carousel-position]');
    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    if (!slides.length) return;

    track.querySelectorAll('[data-carousel-image]').forEach(function (image) {
      function unavailable() {
        image.hidden = true;
        const placeholder = image.parentElement.querySelector('[data-carousel-placeholder]');
        placeholder.hidden = false;
        placeholder.querySelector('span').textContent = 'Foto no disponible';
      }
      image.addEventListener('error', unavailable);
      if (image.complete && image.naturalWidth === 0) unavailable();
    });

    function update() {
      const start = track.scrollLeft;
      const end = start + track.clientWidth;
      const visible = slides.filter(slide => slide.offsetLeft + slide.offsetWidth > start + 2 && slide.offsetLeft < end - 2);
      const first = slides.indexOf(visible[0]) + 1;
      const last = slides.indexOf(visible[visible.length - 1]) + 1;
      const description = first === last ? `${first} de ${slides.length} donaciones` : `${first}–${last} de ${slides.length} donaciones`;
      if (position.textContent !== description) position.textContent = description;
      controls.hidden = track.scrollWidth <= track.clientWidth + 2;
      previous.disabled = start <= 2;
      next.disabled = end >= track.scrollWidth - 2;
    }

    function goTo(index) {
      const slide = slides[Math.max(0, Math.min(index, slides.length - 1))];
      track.scrollTo({ left: slide.offsetLeft, behavior: reducedMotion.matches ? 'auto' : 'smooth' });
    }

    function move(direction) {
      const index = slides.reduce((closest, slide, candidate) =>
        Math.abs(slide.offsetLeft - track.scrollLeft) < Math.abs(slides[closest].offsetLeft - track.scrollLeft) ? candidate : closest, 0);
      goTo(index + direction);
    }

    previous.addEventListener('click', () => move(-1));
    next.addEventListener('click', () => move(1));
    track.addEventListener('scroll', update, { passive: true });
    track.addEventListener('keydown', function (event) {
      if (event.target !== track) return;
      if (!['ArrowLeft', 'ArrowRight', 'Home', 'End'].includes(event.key)) return;
      event.preventDefault();
      if (event.key === 'Home') goTo(0);
      else if (event.key === 'End') goTo(slides.length - 1);
      else move(event.key === 'ArrowRight' ? 1 : -1);
    });
    new ResizeObserver(update).observe(track);
    update();
  });
})();
