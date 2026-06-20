export const ROLES = {
  ADMIN: 'ADMIN',
  MANAGER: 'MANAGER',
  EMPLOYEE: 'EMPLOYEE',
}

export const isAdmin = (user) => user?.role === ROLES.ADMIN
export const isManager = (user) => user?.role === ROLES.MANAGER
export const isEmployee = (user) => user?.role === ROLES.EMPLOYEE
export const isManagerOrAdmin = (user) => isAdmin(user) || isManager(user)
export const canManageProjects = (user) => isManagerOrAdmin(user)
export const canManageTasks = (user) => isManagerOrAdmin(user)
