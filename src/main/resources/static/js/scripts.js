document.addEventListener('DOMContentLoaded', () => {
  const navbarToggle = document.querySelector('[data-navbar-toggle]');
  if (navbarToggle) {
    const targetId = navbarToggle.getAttribute('data-navbar-toggle');
    const navbarMenu = document.getElementById(targetId);

    if (navbarMenu) {
      navbarToggle.addEventListener('click', () => {
        const isOpen = navbarMenu.classList.toggle('show');
        navbarToggle.setAttribute('aria-expanded', String(isOpen));
      });
    }
  }

  const dropdownToggle = document.querySelector('[data-user-dropdown-toggle]');
  if (dropdownToggle) {
    const menuId = dropdownToggle.getAttribute('data-user-dropdown-toggle');
    const dropdownMenu = document.getElementById(menuId);

    if (dropdownMenu) {
      const closeDropdown = () => {
        dropdownMenu.classList.remove('show');
        dropdownToggle.setAttribute('aria-expanded', 'false');
      };

      dropdownToggle.addEventListener('click', (event) => {
        event.preventDefault();
        const isOpen = dropdownMenu.classList.toggle('show');
        dropdownToggle.setAttribute('aria-expanded', String(isOpen));
      });

      document.addEventListener('click', (event) => {
        if (!dropdownMenu.contains(event.target) && !dropdownToggle.contains(event.target)) {
          closeDropdown();
        }
      });

      document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape') {
          closeDropdown();
        }
      });
    }
  }
});
