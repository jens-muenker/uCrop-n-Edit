# No rules needed: the public API is kept because apps reference it, the activity through the manifest and
# the fragment through the rules of androidx.fragment. Add a rule only for code that is reached by reflection.
